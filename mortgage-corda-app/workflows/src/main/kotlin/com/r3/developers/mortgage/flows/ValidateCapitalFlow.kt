package com.r3.developers.mortgage.flows

import com.r3.developers.cordapptemplate.utxoexample.workflows.FinalizeChatSubFlow
import com.r3.developers.mortgage.commands.PropertySaleIntentCommands
import com.r3.developers.mortgage.states.PropertySaleIntentState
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

data class ValidateCapitalFlowArgs(
    val buyerName: String,
    val sellerName: String,
    val propertyPrice: Int,
    val buyerOwnCapital: Int
)

class ValidateCapitalFlow : ClientStartableFlow {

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
        log.info("ValidateCapitalFlow.call() invoked")

        try {
            val args = requestBody.getRequestBodyAs(jsonMarshallingService, ValidateCapitalFlowArgs::class.java)

            val buyer = memberLookup.lookup(MemberX500Name.parse(args.buyerName))
                ?: throw CordaRuntimeException("Buyer not found")
            val seller = memberLookup.lookup(MemberX500Name.parse(args.sellerName))
                ?: throw CordaRuntimeException("Seller not found")

            val state = PropertySaleIntentState(
                id = UUID.randomUUID(),
                buyer = buyer.ledgerKeys.first(),
                seller = seller.ledgerKeys.first(),
                propertyPrice = args.propertyPrice,
                buyerOwnCapital = args.buyerOwnCapital,
                participants = listOf(buyer.ledgerKeys.first(), seller.ledgerKeys.first())
            )

            val txBuilder = ledgerService.createTransactionBuilder()
                .setNotary(memberLookup.myInfo().name)
                .setTimeWindowBetween(Instant.now(), Instant.now().plusMillis(Duration.ofDays(1).toMillis()))
                .addOutputState(state)
                .addCommand(PropertySaleIntentCommands.ValidateCapital())
                .addSignatories(state.participants)

            val signedTx = txBuilder.toSignedTransaction()
            return flowEngine.subFlow(FinalizeChatSubFlow(signedTx, seller.name))

        } catch (e: Exception) {
            log.warn("Failed to validate capital: ${e.message}")
            throw e
        }
    }
}