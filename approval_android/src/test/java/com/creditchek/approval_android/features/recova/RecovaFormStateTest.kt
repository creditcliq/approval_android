package com.creditchek.approval_android.features.recova

import com.creditchek.approval_android.features.recova.data.RecovaProgress
import com.creditchek.approval_android.features.recova.data.models.RecovaBank
import com.creditchek.approval_android.features.recova.data.models.RecovaMandate
import com.creditchek.approval_android.features.recova.data.models.RecovaProduct
import com.creditchek.approval_android.features.recova.data.models.TransferDestination
import com.creditchek.approval_android.features.recova.presentation.RecovaAccountType
import com.creditchek.approval_android.features.recova.presentation.RecovaBankForm
import com.creditchek.approval_android.features.recova.presentation.RecovaCollectionMode
import com.creditchek.approval_android.features.recova.presentation.RecovaDebitType
import com.creditchek.approval_android.features.recova.presentation.RecovaFrequency
import com.creditchek.approval_android.features.recova.presentation.RecovaMandateForm
import com.creditchek.approval_android.features.recova.presentation.capitalizeWords
import com.creditchek.approval_android.features.recova.presentation.formatNaira
import com.creditchek.approval_android.features.recova.presentation.recovaPaymentType
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class RecovaFormStateTest {

    private val gson = Gson()

    private val personalForm = RecovaMandateForm(
        product = RecovaProduct(id = "p1", name = "On-Lending"),
        accountType = RecovaAccountType.PERSONAL,
        bvn = "12345678901",
        frequency = RecovaFrequency.MONTHLY,
        startDate = "01/11/2026",
        endDate = "30/04/2027",
        amount = "150000",
        debitType = RecovaDebitType.ONE_TIME,
        collectionMode = RecovaCollectionMode.AUTO,
        balanceEnquiry = true
    )

    @Test
    fun `personal mandate sends the API's values and no business fields`() {
        val json = gson.toJsonTree(personalForm.toRequest()).asJsonObject

        assertEquals("2026-11-01", json.get("startDate").asString)
        assertEquals("2027-04-30", json.get("endDate").asString)
        assertEquals("150000", json.get("totalAmountDue").asJsonPrimitive.asString)
        assertEquals(true, json.get("totalAmountDue").asJsonPrimitive.isString)
        assertEquals("monthly", json.get("frequency").asString)
        assertEquals("oneTime", json.get("debitType").asString)
        assertEquals("auto", json.get("collectionMode").asString)
        assertEquals("variable", json.get("mandateType").asString)
        assertEquals(false, json.get("corporateAccount").asBoolean)
        assertFalse(json.has("rcNumber"))
        assertFalse(json.has("sessionId")) // the API rejects it
        assertEquals(true, json.get("balanceEnquiry").asBoolean)
    }

    @Test
    fun `business mandate sends the business fields`() {
        val request = personalForm.copy(
            accountType = RecovaAccountType.BUSINESS,
            rcNumber = "RC123",
            businessName = "Flintstone",
            businessPhone = "8012345678",
            businessEmail = "hello@example.com"
        ).toRequest()

        assertEquals(true, request.corporateAccount)
        assertEquals("RC123", request.rcNumber)
        assertEquals("8012345678", request.businessPhone)
    }

    @Test
    fun `validation rejects an end date before the start date`() {
        val form = personalForm.copy(startDate = "02/11/2026", endDate = "01/11/2026")
        assertEquals("End date can't be before the start date", form.validate())
    }

    @Test
    fun `a complete personal form is valid without business fields`() {
        assertNull(personalForm.validate())
    }

    @Test
    fun `bank code reads the live field and the documented one`() {
        val live = gson.fromJson("""{"name":"Access Bank","code":"044"}""", RecovaBank::class.java)
        val documented = gson.fromJson("""{"name":"Access Bank","bank_code":"044"}""", RecovaBank::class.java)

        assertEquals("044", live.code)
        assertEquals("044", documented.code)
    }

    @Test
    fun `amounts parse from JSON numbers and strings`() {
        val fromNumber = gson.fromJson("""{"outstandingBalance":150000.5}""", RecovaMandate::class.java)
        val fromString = gson.fromJson("""{"outstandingBalance":"150000"}""", RecovaMandate::class.java)

        assertEquals("₦150,000.5", formatNaira(fromNumber.outstandingBalance))
        assertEquals("₦150,000", formatNaira(fromString.outstandingBalance))
        assertEquals("---", formatNaira(null))
    }

    @Test
    fun `micro-deposit address defaults to Nigeria`() {
        val request = RecovaBankForm(
            accountNumber = "0123456789",
            bank = RecovaBank(name = "Access Bank", code = "044"),
            email = "ada@example.com"
        ).toRequest(RecovaMandate(id = "m1", appId = "a1", businessId = "b1"), "session-1")

        assertEquals("Nigeria", request.address)
        assertEquals("044", request.bankCode)
    }

    @Test
    fun `the first bank is primary and later ones are backup`() {
        assertEquals("Primary", recovaPaymentType(0))
        assertEquals("Backup", recovaPaymentType(1))
    }

    @Test
    fun `saved progress round-trips through JSON`() {
        val progress = RecovaProgress(
            sessionId = "session-1",
            productName = "On-Lending",
            mandate = RecovaMandate(id = "m1", outstandingBalance = "150000"),
            destination = TransferDestination("2405567816", "Providus Bank"),
            bankLogoUrl = null,
            paymentType = "Primary",
            linkedBankCount = 1,
            transferConfirmed = true
        )

        assertEquals(progress, gson.fromJson(gson.toJson(progress), RecovaProgress::class.java))
    }

    @Test
    fun `labels are capitalised for the summary`() {
        assertEquals("One Time", capitalizeWords("oneTime"))
        assertEquals("Recurring", capitalizeWords("recurring"))
        assertEquals("---", capitalizeWords(null))
    }
}
