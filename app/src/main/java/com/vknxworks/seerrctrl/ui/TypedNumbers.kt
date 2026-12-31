package com.vknxworks.seerrctrl.ui

/**
 * Numbers in a text field. What is typed stays as typed as long as it can become one: "1," is the
 * beginning of "1, 2" and "-" that of "-1", though neither is worth more than what stands before it.
 */
internal object TypedNumbers {
    private val ONE = Regex("-?\\d*([.,]\\d*)?")
    private val LIST = Regex("[\\d, ]*")
    private val GAP = Regex("[, ]+")

    fun mayBeOne(text: String): Boolean = ONE.matches(text)

    fun one(text: String): Number? = text.replace(',', '.').let { it.toLongOrNull() ?: it.toDoubleOrNull() }

    fun mayBeList(text: String): Boolean = LIST.matches(text) && parts(text).all { it.toLongOrNull() != null }

    fun list(text: String): List<Long> = parts(text).mapNotNull { it.toLongOrNull() }

    private fun parts(text: String) = text.split(GAP).filter { it.isNotEmpty() }

    fun words(text: String): List<String> = text.split(',').map { it.trim() }.filter { it.isNotEmpty() }
}
