package com.creditchek.approval_android.features.income

import com.creditchek.approval_android.features.income.presentation.IncomePersonalInfo
import com.google.gson.Gson
import com.google.gson.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IncomeFormStateTest {

    private val gson = Gson()

    /** The API returns 400 "<field> is not allowed" for any key outside MOBILE_API §3.1. */
    @Test
    fun onlyDocumentedFieldsAreSent() {
        val form = IncomePersonalInfo(
            firstName = "Ada",
            lastName = "Obi",
            phone = "8012345678",
            dob = "25/03/1990",
            bvn = "12345678901",
            residenceDuration = "1-2 years",
            educationalQualification = "BSc",
            netIncome = "500000",
            occupation = "Engineer",
            guarantorName = "Chidi Obi"
        )
        val body = gson.toJsonTree(form.toRequest()) as JsonObject

        val allowed = setOf(
            "fullName", "email", "phoneNumber", "dateOfBirth", "gender", "country",
            "bvn", "nationalId", "residentialAddress", "residenceType", "maritalStatus"
        )
        assertTrue("Unexpected keys: ${body.keySet() - allowed}", allowed.containsAll(body.keySet()))
        assertEquals("Ada Obi", body["fullName"].asString)
        assertEquals("25/03/1990", body["dateOfBirth"].asString)
        assertEquals("12345678901", body["bvn"].asString)
    }
}
