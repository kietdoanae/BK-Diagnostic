package com.example.bkdiagnostic.obd

import com.example.bkdiagnostic.communication.CanFrame
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CopyOnWriteArrayList

/**
 * ECU giả lập trên bus CAN: trả lời request functional/physical theo bảng
 * [handler], tự chia ISO-TP (FF + chờ FC + CF) khi phản hồi > 7 byte.
 */
private class FakeBus(private val ecus: Map<Int, (ByteArray) -> List<ByteArray>>) : CanLink {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val flow = MutableSharedFlow<CanFrame>(extraBufferCapacity = 256)
    override val incoming: SharedFlow<CanFrame> = flow
    val sent = CopyOnWriteArrayList<CanFrame>()
    private val fcWaiters = HashMap<Int, CompletableDeferred<Unit>>()

    override suspend fun send(frame: CanFrame) {
        sent += frame
        val d = frame.data
        if ((d[0].toInt() and 0xF0) == 0x30) {            // Flow Control từ tester
            synchronized(fcWaiters) { fcWaiters.remove(frame.id) }?.complete(Unit)
            return
        }
        val len = d[0].toInt() and 0x0F
        val req = d.copyOfRange(1, 1 + len)
        for ((respId, handler) in ecus) {
            val physical = respId - 8
            if (frame.id != 0x7DF && frame.id != physical) continue
            val replies = handler(req)
            scope.launch {
                delay(5)
                for (r in replies) transmit(respId, r)
            }
        }
    }

    private suspend fun transmit(id: Int, msg: ByteArray) {
        if (msg.size <= 7) {
            flow.emit(CanFrame(id, 8, IsoTp.singleFrame(msg)))
            return
        }
        val fc = CompletableDeferred<Unit>()
        synchronized(fcWaiters) { fcWaiters[id - 8] = fc }
        val ff = ByteArray(8)
        ff[0] = (0x10 or (msg.size shr 8)).toByte(); ff[1] = msg.size.toByte()
        msg.copyInto(ff, 2, 0, 6)
        flow.emit(CanFrame(id, 8, ff))
        withTimeout(1000) { fc.await() }
        var off = 6; var sn = 1
        while (off < msg.size) {
            val cf = ByteArray(8)
            cf[0] = (0x20 or sn).toByte()
            val n = minOf(7, msg.size - off)
            msg.copyInto(cf, 1, off, off + n)
            off += n; sn = (sn + 1) and 0x0F
            delay(1)
            flow.emit(CanFrame(id, 8, cf))
        }
    }
}

private fun b(vararg v: Int) = ByteArray(v.size) { v[it].toByte() }

class ObdStackTest {

    private var bus: FakeBus? = null
    @After fun tearDown() { bus?.scope?.cancel() }

    private val VIN = "MNCUMFF50KW123456"

    /** ECM (7E8): VIN đa khung, 3 DTC, PID 0C/0D; TCM (7E9): 1 DTC, NRC cho 09 02. */
    private fun ranger(): FakeBus {
        val ecm: (ByteArray) -> List<ByteArray> = { r ->
            val sid = r[0].toInt() and 0xFF
            val p = if (r.size > 1) r[1].toInt() and 0xFF else -1
            when {
                sid == 0x09 && p == 0x02 -> listOf(b(0x49, 0x02, 0x01) + VIN.toByteArray())
                sid == 0x09 && p == 0x0A -> listOf(b(0x49, 0x0A, 0x01) + "ECM\u0000-EngineControl".padEnd(20, '\u0000').toByteArray())
                sid == 0x01 && p == 0x00 -> listOf(b(0x41, 0x00, 0x98, 0x18, 0x80, 0x01))
                sid == 0x01 && p == 0x20 -> listOf(b(0x41, 0x20, 0x80, 0x00, 0x00, 0x00))
                sid == 0x01 && p == 0x01 -> listOf(b(0x41, 0x01, 0x83, 0x07, 0x65, 0x04))
                sid == 0x01 && p == 0x0C -> listOf(b(0x41, 0x0C, 0x1A, 0xF8))
                sid == 0x03 -> listOf(b(0x43, 0x03, 0x03, 0x01, 0x04, 0x20, 0xC1, 0x00))
                sid == 0x04 -> listOf(b(0x7F, 0x04, 0x78), b(0x44))
                else -> listOf(b(0x7F, sid, 0x12))
            }
        }
        val tcm: (ByteArray) -> List<ByteArray> = { r ->
            val sid = r[0].toInt() and 0xFF
            val p = if (r.size > 1) r[1].toInt() and 0xFF else -1
            when {
                sid == 0x01 && p == 0x00 -> listOf(b(0x41, 0x00, 0x80, 0x00, 0x00, 0x00))
                sid == 0x03 -> listOf(b(0x43, 0x01, 0x07, 0x00))
                sid == 0x09 -> listOf(b(0x7F, 0x09, 0x12))
                sid == 0x04 -> listOf(b(0x44))
                else -> emptyList()
            }
        }
        return FakeBus(mapOf(0x7E8 to ecm, 0x7E9 to tcm)).also { bus = it }
    }

    // ── ISO-TP ──────────────────────────────────────────────────────────────

    @Test fun isoTp_singleFrame_padded() {
        assertArrayEquals(b(0x02, 0x09, 0x02, 0, 0, 0, 0, 0), IsoTp.singleFrame(b(0x09, 0x02)))
    }

    @Test fun isoTp_reassembles_and_detects_bad_sequence() {
        val rx = IsoTp.Receiver()
        assertTrue(rx.feed(b(0x10, 0x0A, 1, 2, 3, 4, 5, 6)) is IsoTp.Event.NeedFlowControl)
        val done = rx.feed(b(0x21, 7, 8, 9, 10, 0, 0, 0))
        assertTrue(done is IsoTp.Event.Complete)
        assertArrayEquals(b(1, 2, 3, 4, 5, 6, 7, 8, 9, 10), (done as IsoTp.Event.Complete).payload)

        rx.feed(b(0x10, 0x14, 1, 2, 3, 4, 5, 6))
        assertTrue(rx.feed(b(0x22, 0, 0, 0, 0, 0, 0, 0)) is IsoTp.Event.Error)
        assertFalse(rx.isBusy)
    }

    // ── J1979 decoders ──────────────────────────────────────────────────────

    @Test fun supportedPids_bitmap() {
        // 98 18 80 01 → 01,04,05,0C,0D,11,20
        assertEquals(setOf(0x01, 0x04, 0x05, 0x0C, 0x0D, 0x11, 0x20), J1979.parseSupported(0, b(0x98, 0x18, 0x80, 0x01)))
    }

    @Test fun dtc_decoding() {
        assertEquals("P0301", J1979.decodeDtc(0x03, 0x01))
        assertEquals("C0420", J1979.decodeDtc(0x44, 0x20))
        assertEquals("U0100", J1979.decodeDtc(0xC1, 0x00))
        assertEquals("B1234", J1979.decodeDtc(0x92, 0x34))
        assertNull(J1979.decodeDtc(0, 0))
        assertEquals(listOf("P0301", "P0420", "U0100"),
            J1979.parseDtcResponse(b(0x43, 0x03, 0x03, 0x01, 0x04, 0x20, 0xC1, 0x00)))
        assertEquals(emptyList<String>(), J1979.parseDtcResponse(b(0x43, 0x00)))
    }

    @Test fun pid_formulas() {
        assertEquals("1726 rpm", J1979.decodePid(0x0C, b(0x1A, 0xF8)))
        assertEquals("50 °C", J1979.decodePid(0x05, b(90)))
        assertEquals("13.80 V", J1979.decodePid(0x42, b(0x35, 0xE8)))
        assertNull(J1979.decodePid(0x0C, b(0x1A)))
    }

    @Test fun monitorStatus() {
        val m = J1979.parseMonitorStatus(b(0x83, 0x07, 0x65, 0x04))!!
        assertTrue(m.milOn); assertEquals(3, m.dtcCount); assertFalse(m.compressionIgnition)
        assertTrue(m.monitors.first { it.name == "Misfire" }.complete)
        // C = 0x65: xúc tác (bit0), EVAP (bit2), O2 (bit5), sấy O2 (bit6) được hỗ trợ
        // D = 0x04: chỉ EVAP chưa hoàn tất
        val cat = m.monitors.first { it.name == "Catalyst" }
        assertTrue(cat.supported && cat.complete)
        val evap = m.monitors.first { it.name.startsWith("EVAP") }
        assertTrue(evap.supported && !evap.complete)
        assertFalse(m.monitors.first { it.name == "Secondary Air" }.supported)
    }

    @Test fun vin_parsing_and_decoding() {
        assertEquals(VIN, J1979.parseVin(b(0x49, 0x02, 0x01) + VIN.toByteArray()))
        assertEquals("1M8GDM9AXKP042788", J1979.parseVin(b(0x49, 0x02) + "1M8GDM9AXKP042788".toByteArray()))
        assertNull(J1979.parseVin(b(0x49, 0x02, 0x01, 0x41)))

        assertEquals('X', VinDecoder.computeCheckDigit("1M8GDM9AXKP042788"))
        val us = VinDecoder.decode("1FTER4FH5KLA12345", currentYear = 2026)
        assertEquals("Ford", us.make); assertEquals(2019, us.modelYear); assertEquals("United States", us.country)

        val th = VinDecoder.decode(VIN, currentYear = 2026)
        assertEquals("Ford (Thailand)", th.make); assertEquals(2019, th.modelYear); assertEquals("Thailand", th.country)
        assertTrue(th.valid)

        assertFalse(VinDecoder.decode("1FTER4FH5KLA1234O").valid)
    }

    // ── ObdClient với ECU giả lập ───────────────────────────────────────────

    @Test fun functional_vin_multiframe_from_ecm_and_nrc_from_tcm() = runBlocking {
        val bus = ranger()
        val client = ObdClient(bus)
        val replies = client.request(b(0x09, 0x02))
        assertEquals(2, replies.size)
        val ecm = replies.first { it.ecu == 0x7E8 } as ObdReply.Positive
        assertEquals(VIN, J1979.parseVin(ecm.data))
        val tcm = replies.first { it.ecu == 0x7E9 } as ObdReply.Negative
        assertEquals(0x12, tcm.nrc)
        // Flow Control phải gửi tới địa chỉ vật lý của ECM (0x7E0)
        assertTrue(bus.sent.any { it.id == 0x7E0 && it.data[0] == 0x30.toByte() })
    }

    @Test fun session_identify_flow() = runBlocking {
        val session = ObdSession(ObdClient(ranger()))
        val sup = session.supportedPids(0x01)
        assertEquals(setOf(0x7E8, 0x7E9), sup.values.keys)
        assertTrue(0x21 in sup.values[0x7E8]!!)            // đọc tiếp bitmap 01 20
        assertEquals(0x7E8 to VIN, session.readVin())

        val dtcs = session.readDtcs(0x03)
        assertEquals(listOf("P0301", "P0420", "U0100"), dtcs.values[0x7E8])
        assertEquals(listOf("P0700"), dtcs.values[0x7E9])

        assertEquals("1726 rpm", session.readPid(0x0C).values[0x7E8])

        val name = session.readInfo(0x0A).values[0x7E8]!!
        assertEquals("ECM (EngineControl)", J1979.parseEcuName(name))
    }

    @Test fun clear_with_response_pending() = runBlocking {
        val session = ObdSession(ObdClient(ranger()))
        val r = session.clearDtcs()
        assertEquals(setOf(0x7E8, 0x7E9), r.values.keys)   // ECM trả 7F 04 78 rồi 44
    }

    @Test fun demo_simulator_full_flow() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            val s = ObdSession(ObdClient(SimulatedEcuLink(scope)))
            val sup = s.supportedPids(0x01)
            assertEquals(setOf(0x7E8, 0x7E9), sup.values.keys)
            assertTrue(sup.values[0x7E8]!!.containsAll(listOf(0x0C, 0x1C, 0x21, 0x42)))
            assertEquals(0x7E8 to SimulatedEcuLink.DEMO_VIN, s.readVin())
            assertTrue(VinDecoder.decode(SimulatedEcuLink.DEMO_VIN).valid)
            assertEquals(listOf("P0401", "P2463"), s.readDtcs(0x03).values[0x7E8])
            assertEquals(listOf("P0730"), s.readDtcs(0x03).values[0x7E9])
            assertEquals(listOf("P0299"), s.readDtcs(0x07).values[0x7E8])
            val ff = s.readFreezeFrame().values[0x7E8]!!
            assertEquals("P0401", ff.dtc); assertEquals(4, ff.values.size)
            val mon = s.readMonitorStatus().values[0x7E8]!!
            assertTrue(mon.milOn && mon.compressionIgnition)
            assertEquals(setOf(0x7E8, 0x7E9), s.clearDtcs().values.keys)
            assertEquals(emptyList<String>(), s.readDtcs(0x03).values[0x7E8])
        } finally { scope.cancel() }
    }

    @Test fun no_ecu_returns_empty_quickly() = runBlocking {
        val bus = FakeBus(emptyMap()).also { this@ObdStackTest.bus = it }
        val t0 = System.currentTimeMillis()
        val r = ObdClient(bus).request(b(0x01, 0x00))
        assertTrue(r.isEmpty())
        assertTrue(System.currentTimeMillis() - t0 < 1000)
    }

    @org.junit.Test
    fun decodesPidsReportedMissingOnBench() {
        fun b(vararg v: Int) = ByteArray(v.size) { v[it].toByte() }
        assertEquals("0.450 V, STFT 3.1 %", J1979.decodePid(0x14, b(90, 132)))
        assertEquals("0.800 V", J1979.decodePid(0x15, b(160, 0xFF)))
        assertEquals("MIL ON, 2 DTC, ready 3/3", J1979.decodePid(0x01, b(0x82, 0x07, 0x00, 0x00)))
        assertEquals("ready 3/3", J1979.decodePid(0x41, b(0x00, 0x07, 0x00, 0x00)))
        assertEquals("50.2 %", J1979.decodePid(0x47, b(128)))
        assertEquals("100.0 %", J1979.decodePid(0x4A, b(255)))
        assertEquals("0.0 %", J1979.decodePid(0x4B, b(0)))
        assertEquals("25.1 %", J1979.decodePid(0x2E, b(64)))
        assertEquals("-2.00 Pa", J1979.decodePid(0x32, b(0xFF, 0xF8)))
        assertEquals("Absolute Throttle Position B", J1979.pidName(0x47))
    }
}
