package com.nityaone.app.data.auth

data class CountryInfo(
    val countryCode: String, // e.g. "IN"
    val dialCode: String,    // e.g. "+91"
    val flagEmoji: String,   // e.g. "🇮🇳"
    val name: String,        // e.g. "India"
    val nationalLength: Int, // e.g. 10
    val exampleNumber: String // e.g. "98765 43210"
)

object PhoneAuthUtils {

    val SUPPORTED_COUNTRIES = listOf(
        CountryInfo(
            countryCode = "IN",
            dialCode = "+91",
            flagEmoji = "🇮🇳",
            name = "India",
            nationalLength = 10,
            exampleNumber = "98765 43210"
        ),
        CountryInfo(
            countryCode = "US",
            dialCode = "+1",
            flagEmoji = "🇺🇸",
            name = "United States",
            nationalLength = 10,
            exampleNumber = "202 555 0123"
        ),
        CountryInfo(
            countryCode = "GB",
            dialCode = "+44",
            flagEmoji = "🇬🇧",
            name = "United Kingdom",
            nationalLength = 10,
            exampleNumber = "7911 123456"
        ),
        CountryInfo(
            countryCode = "AE",
            dialCode = "+971",
            flagEmoji = "🇦🇪",
            name = "United Arab Emirates",
            nationalLength = 9,
            exampleNumber = "50 123 4567"
        ),
        CountryInfo(
            countryCode = "SG",
            dialCode = "+65",
            flagEmoji = "🇸🇬",
            name = "Singapore",
            nationalLength = 8,
            exampleNumber = "8123 4567"
        ),
        CountryInfo(
            countryCode = "CA",
            dialCode = "+1",
            flagEmoji = "🇨🇦",
            name = "Canada",
            nationalLength = 10,
            exampleNumber = "416 555 0123"
        ),
        CountryInfo(
            countryCode = "AU",
            dialCode = "+61",
            flagEmoji = "🇦🇺",
            name = "Australia",
            nationalLength = 9,
            exampleNumber = "412 345 678"
        )
    )

    val DEFAULT_COUNTRY = SUPPORTED_COUNTRIES.first() // India (+91)

    /**
     * Normalizes phone number into strict E.164 standard.
     * E.g. India "+91" + "98765 43210" -> "+919876543210"
     */
    fun normalizeToE164(dialCode: String, nationalNumber: String): String {
        val cleanNational = nationalNumber.replace(Regex("[^0-9]"), "")
        val cleanDial = if (dialCode.startsWith("+")) dialCode else "+$dialCode"
        return if (nationalNumber.trim().startsWith("+")) {
            // Already includes international dial code
            "+" + nationalNumber.replace(Regex("[^0-9]"), "")
        } else {
            cleanDial + cleanNational
        }
    }

    /**
     * Validates whether input is a valid phone number given national digits and country.
     */
    fun isValidPhoneNumber(dialCode: String, nationalNumber: String): String? {
        val digitsOnly = nationalNumber.replace(Regex("[^0-9]"), "")
        if (digitsOnly.isBlank()) {
            return "Please enter your mobile number."
        }

        val country = SUPPORTED_COUNTRIES.find { it.dialCode == dialCode }
        val expectedLength = country?.nationalLength ?: 10

        // Handle case if user typed dial code inside the national number field
        if (nationalNumber.trim().startsWith("+")) {
            val totalDigits = digitsOnly.length
            return if (totalDigits in 10..15) null else "Please enter a valid mobile number with country code."
        }

        return when {
            digitsOnly.length < expectedLength -> "Mobile number must be at least $expectedLength digits."
            digitsOnly.length > expectedLength + 2 -> "Mobile number is too long."
            else -> null // Valid
        }
    }

    /**
     * Masks phone number for OTP verification screen:
     * E.g. "+919876543210" -> "+91 ••••••3210"
     */
    fun maskPhoneForOtp(phoneE164: String): String {
        if (phoneE164.length < 8) return phoneE164
        val dialPart = when {
            phoneE164.startsWith("+91") -> "+91 "
            phoneE164.startsWith("+971") -> "+971 "
            phoneE164.startsWith("+44") -> "+44 "
            phoneE164.startsWith("+65") -> "+65 "
            phoneE164.startsWith("+61") -> "+61 "
            phoneE164.startsWith("+1") -> "+1 "
            else -> phoneE164.take(3) + " "
        }
        val last4 = phoneE164.takeLast(4)
        return "$dialPart••••••$last4"
    }

    /**
     * Masks phone number for Profile screen:
     * E.g. "+919876543210" -> "+91 98••• ••210"
     */
    fun maskPhoneForProfile(phoneE164: String): String {
        if (phoneE164.length < 8) return phoneE164
        val clean = phoneE164.trim()
        val dialPart = when {
            clean.startsWith("+91") -> "+91 "
            clean.startsWith("+971") -> "+971 "
            clean.startsWith("+44") -> "+44 "
            clean.startsWith("+65") -> "+65 "
            clean.startsWith("+61") -> "+61 "
            clean.startsWith("+1") -> "+1 "
            else -> clean.take(3) + " "
        }
        val nationalPart = clean.removePrefix(dialPart.trim()).replace(" ", "")
        return if (nationalPart.length >= 7) {
            val first2 = nationalPart.take(2)
            val last3 = nationalPart.takeLast(3)
            "$dialPart$first2••• ••$last3"
        } else {
            maskPhoneForOtp(clean)
        }
    }
}
