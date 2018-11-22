package bb.reports

import bb.functions.BookingNoticeFunctions
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import java.util.concurrent.TimeUnit

object BookingNoticeStatsReport {

    /**
     * Update access token in Helper.kt to exec against api.
     */
    @JvmStatic
    fun main(args: Array<String>) {
        RestAssured.baseURI = "https://api.inttra.com/"
        RestAssured.defaultParser = Parser.JSON

        val stats = arrayListOf(
                "2018-09-05",
                "2018-09-06",
                "2018-09-07"
        ).map {
            val dateFrom = "${it}T00:00:00"
            val dateTo = "${it}T23:59:59"
            val findByDateRange = BookingNoticeFunctions.findByDateRange(dateFrom, dateTo)
            TimeUnit.SECONDS.sleep(5) // ddb rcu cooldown
            getStats(findByDateRange, it)
        }

        //format report
        stats.forEach { println(it) }

    }

    private fun getStats(findByDateRange: Array<BookingNotice>, date: String): BookingNoticesStats {
        val externalConfirmationsCount = findByDateRange.filter {
            it.source == "External" && it.state == "Confirm"
        }.count()
        val internalConfirmationsCount = findByDateRange.filter {
            it.source == "INTTRA" && it.state == "Confirm"
        }.count()
        val externalRequestsCount = findByDateRange.filter {
            it.source == "External" && it.state == "Request"
        }.count()
        val externalTerminationsCount = findByDateRange.filter {
            it.source == "External" && (it.state == "Cancel" || it.state == "Decline")
        }.count()
        val internalTerminationsCount = findByDateRange.filter {
            it.source == "INTTRA" && (it.state == "Cancel" || it.state == "Decline")
        }.count()
        val externalAmendmentsCount = findByDateRange.filter {
            it.source == "External" && it.state == "Amend"
        }.count()
        val internalAmendmentsCount = findByDateRange.filter {
            it.source == "INTTRA" && it.state == "Amend"
        }.count()
        val matchedAllocRequestsCount = findByDateRange.filter {
            (it.bookingEvents ?: arrayListOf()).filter {
                it is BookingEvent.AllocationMatched
            }.count() > 0
        }.count()
        val matchedSupplyRequestsCount = findByDateRange.filter {
            (it.bookingEvents ?: arrayListOf()).filter {
                it is BookingEvent.SupplyMatched
            }.count() > 0
        }.count()
        val confirmedAllocMatchesCount = findByDateRange.filter {
            (it.bookingEvents ?: arrayListOf()).filter {
                it is BookingEvent.AllocationMatchConfirmed
            }.count() > 0
        }.count()
        val confirmedAllocMatchesInTeu = findByDateRange.map {
            (it.bookingEvents ?: arrayListOf()).filter {
                it is BookingEvent.AllocationMatchConfirmed
            }.sumBy {
                val e = it as BookingEvent.AllocationMatchConfirmed
                e.bookedTeuQuantity
            }
        }.sum()
        val confirmedSupplyMatchesInTeu = findByDateRange.map {
            (it.bookingEvents ?: arrayListOf()).filter {
                it is BookingEvent.SupplyMatchConfirmed
            }.sumBy {
                val e = it as BookingEvent.SupplyMatchConfirmed
                e.bookedTeuQuantity
            }
        }.sum()
        val confirmedSupplyMatchesCount = findByDateRange.filter {
            (it.bookingEvents ?: arrayListOf()).filter {
                it is BookingEvent.SupplyMatchConfirmed
            }.count() > 0
        }.count()
        val rejectedRequests = findByDateRange.filter {
            (it.bookingEvents ?: arrayListOf()).filter {
                it is BookingEvent.RequestRejected
            }.count() > 0
        }.count()
        val shallowRequests = findByDateRange.filter {
            (it.bookingEvents ?: arrayListOf()).filter {
                it is BookingEvent.NoSupplyMatched
            }.count() > 0
        }.count()
        val shallowFFRefs = findByDateRange.filter { bookingNotice ->
            (bookingNotice.bookingEvents ?: arrayListOf()).asSequence()
                    .filter {
                        it is BookingEvent.NoSupplyMatched
                    }.count() > 0
        }.map { it.freightForwarderReference }
                .toTypedArray()
        return BookingNoticesStats(
                date = date,
                externalRequestsCount = externalRequestsCount,
                rejectedRequestsCount = rejectedRequests,
                externalConfirmationsCount = externalConfirmationsCount,
                internalConfirmationsCount = internalConfirmationsCount,
                externalTerminationsCount = externalTerminationsCount,
                internalTerminationsCount = internalTerminationsCount,
                externalAmendmentsCount = externalAmendmentsCount,
                internalAmendmentsCount = internalAmendmentsCount,
                matchedAllocRequestsCount = matchedAllocRequestsCount,
                confirmedAllocMatchesCount = confirmedAllocMatchesCount,
                confirmedAllocMatchesInTeu = confirmedAllocMatchesInTeu,
                matchedSupplyRequestsCount = matchedSupplyRequestsCount,
                confirmedSupplyMatchesCount = confirmedSupplyMatchesCount,
                confirmedSupplyMatchesInTeu = confirmedSupplyMatchesInTeu,
                shallowRequestsCount = shallowRequests,
                shallowFFRefs = shallowFFRefs
        )
    }
}