package bb.reports

data class BookingNoticesStats(
        val date: String,
        val externalRequestsCount: Int,
        val rejectedRequestsCount: Int,
        val confirmedSupplyMatchesInTeu: Int,
        val confirmedSupplyMatchesCount: Any,
        val externalConfirmationsCount: Int,
        val internalConfirmationsCount: Int,
        val externalTerminationsCount: Int,
        val internalTerminationsCount: Int,
        val externalAmendmentsCount: Int,
        val internalAmendmentsCount: Int,
        val matchedAllocRequestsCount: Int,
        val confirmedAllocMatchesCount: Int,
        val confirmedAllocMatchesInTeu: Int,
        val matchedSupplyRequestsCount: Int,
        val shallowRequestsCount: Int,
        val shallowFFRefs: Array<String>
)