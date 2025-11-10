package com.r3.developers.mortgage.flows

import com.r3.developers.cordapptemplate.utxoexample.workflows.FinalizeChatSubFlow
import com.r3.developers.mortgage.commands.DepositCommands
import com.r3.developers.mortgage.states.DepositState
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

data class PayDepositFlowArgs(
    val propertyId: UUID,
    val buyerName: String,
    val recipientName: String,
    val amount: Int
)

class PayDepositFlow : ClientStartableFlow {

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
        log.info("PayDepositFlow.call() invoked")

        try {
            val args = requestBody.getRequestBodyAs(jsonMarshallingService, PayDepositFlowArgs::class.java)

            val buyer = memberLookup.lookup(MemberX500Name.parse(args.buyerName))
                ?: throw CordaRuntimeException("Buyer not found")
            val recipient = memberLookup.lookup(MemberX500Name.parse(args.recipientName))
                ?: throw CordaRuntimeException("Recipient not found")

            val state = DepositState(
                id = UUID.randomUUID(),
                propertyId = args.propertyId,
                buyer = buyer.ledgerKeys.first(),
                recipient = recipient.ledgerKeys.first(),
                amount = args.amount,
                participants = listOf(buyer.ledgerKeys.first(), recipient.ledgerKeys.first())
            )

            val txBuilder = ledgerService.createTransactionBuilder()
                .setNotary(memberLookup.myInfo().name)
                .setTimeWindowBetween(Instant.now(), Instant.now().plus(Duration.ofDays(1)))
                .addOutputState(state)
                .addCommand(DepositCommands.Record())
                .addSignatories(state.participants)

            val signedTx = txBuilder.toSignedTransaction()
            return flowEngine.subFlow(FinalizeChatSubFlow(signedTx, recipient.name))

        } catch (e: Exception) {
            log.warn("Failed to record deposit: ${e.message}")
            throw e
        }
    }
}