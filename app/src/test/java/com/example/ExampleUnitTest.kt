package com.example

import com.example.util.PosbinduStandards
import com.example.util.QrCodeUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testHitungImtDanKlasifikasi() {
        // BB = 70kg, TB = 165cm -> IMT = 70 / (1.65 * 1.65) = 25.7 (Obesitas I)
        val imt = PosbinduStandards.hitungImt(70.0, 165.0)
        assertEquals(25.7, imt, 0.1)

        val status = PosbinduStandards.getStatusImt(imt)
        assertEquals("Obesitas I", status.label)
        assertTrue(status.isAbnormal)

        // BB = 55kg, TB = 165cm -> IMT = 20.2 (Normal)
        val imtNormal = PosbinduStandards.hitungImt(55.0, 165.0)
        val statusNormal = PosbinduStandards.getStatusImt(imtNormal)
        assertEquals("Normal (Ideal)", statusNormal.label)
        assertFalse(statusNormal.isAbnormal)
    }

    @Test
    fun testKlasifikasiTensiKemenkes() {
        val normal = PosbinduStandards.getStatusTensi(115, 75)
        assertEquals("Normal", normal.label)
        assertFalse(normal.isAbnormal)

        val hiper1 = PosbinduStandards.getStatusTensi(145, 92)
        assertEquals("Hipertensi Derajat 1", hiper1.label)
        assertTrue(hiper1.isAbnormal)

        val hiper2 = PosbinduStandards.getStatusTensi(165, 105)
        assertEquals("Hipertensi Derajat 2", hiper2.label)
        assertTrue(hiper2.isAbnormal)
    }

    @Test
    fun testObesitasSentralLingkarPinggang() {
        // Laki-laki: >90 cm
        assertTrue(PosbinduStandards.isObesitasSentral(95.0, "L"))
        assertFalse(PosbinduStandards.isObesitasSentral(88.0, "L"))

        // Perempuan: >80 cm
        assertTrue(PosbinduStandards.isObesitasSentral(84.0, "P"))
        assertFalse(PosbinduStandards.isObesitasSentral(76.0, "P"))
    }

    @Test
    fun testQrPayloadAndParsing() {
        val payload = QrCodeUtil.createPayload("3201015607750001", "Bambang")
        assertEquals("POSBINDU:3201015607750001:Bambang", payload)

        val parsedNik = QrCodeUtil.parsePayloadNik(payload)
        assertEquals("3201015607750001", parsedNik)
    }
}
