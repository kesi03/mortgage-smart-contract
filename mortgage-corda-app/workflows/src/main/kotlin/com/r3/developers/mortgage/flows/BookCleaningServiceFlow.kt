package com.r3.developers.mortgage.flows

import com.r3.developers.cordapptemplate.utxoexample.workflows.FinalizeChatSubFlow
import com.r3.developers.mortgage.commands.ServiceBookingCommands
import com.r3.developers.mortgage.states.ServiceBookingState
import net.corda.v5.application.flows.*
import net.corda.v5.application.marshalling.JsonMarshallingService
import net.corda.v5.application.membership.MemberLookup
import net.corda.v5.base.annotations.Suspendable
import net.corda.v5.base.exceptions.CordaRuntimeException
import net.corda.v5.base.types.MemberX500Name
import net.corda.v5.ledger.utxo.UtxoLedgerService
import org.slf4j.LoggerFactory
import java.time.Duration
import java.time.Instant
import java.util.*

data class BookCleaningServiceFlowArgs(
    val propertyId: UUID,
    val sellerName: String,
    val providerName: String,
    val scheduledDate: Instant
)

class BookCleaningServiceFlow : ClientStartableFlow {

    private companion object {
        val log = LoggerFactory.getLogger(this::class.java.enclosingClass)
    }

    @CordaInject
    lateinit var jsonMarshallingService: JsonMarshallingService

    @CordaInject
    lateinit var memberLookup: MemberLookup

    @CordaInject
    lateinit var ledgerService: UtxoLedgerService

    @CordaInject
    lateinit var flowEngine: FlowEngine

    @Suspendable
    override fun call(requestBody: ClientRequestBody): String {
        log.info("BookCleaningServiceFlow.call() invoked")

        try {
            val args = requestBody.getRequestBodyAs(jsonMarshallingService, BookCleaningServiceFlowArgs::class.java)

            val seller = memberLookup.lookup(MemberX500Name.parse(args.sellerName))
                ?: throw CordaRuntimeException("Seller not found")
            val provider = memberLookup.lookup(MemberX500Name.parse(args.providerName))
                ?: throw CordaRuntimeException("Provider not found")

            val state = ServiceBookingState(
                id = UUID.randomUUID(),
                propertyId = args.propertyId,
                serviceType = "CleaningService",
                requester = seller.ledgerKeys.first(),
                provider = provider.ledgerKeys.first(),
                scheduledDate = args.scheduledDate,
                completed = false,
                participants = listOf(seller.ledgerKeys.first(), provider.ledgerKeys.first())
            )

            val txBuilder = ledgerService.createTransactionBuilder()
                .setNotary(memberLookup.myInfo().name)
                .setTimeWindowBetween(Instant.now(), Instant.now().plus(Duration.ofDays(1)))
                .addOutputState(state)
                .addCommand(ServiceBookingCommands.Book())
                .addSignatories(state.participants)

            val signedTx = txBuilder.toSignedTransaction()
            return flowEngine.subFlow(FinalizeChatSubFlow(signedTx, provider.name))

        } catch (e: Exception) {
            log.warn("Failed to book cleaning service: ${e.message}")
            throw e
        }
    }
}