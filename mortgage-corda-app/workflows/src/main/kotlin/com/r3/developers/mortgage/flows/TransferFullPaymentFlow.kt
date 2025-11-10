package com.r3.developers.mortgage.flows

import com.r3.developers.cordapptemplate.utxoexample.workflows.FinalizeChatSubFlow
import com.r3.developers.mortgage.commands.FullPaymentCommands
import com.r3.developers.mortgage.states.FullPaymentState
import com.r3.developers.mortgage.states.MortgagePromiseState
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

data class TransferFullPaymentFlowArgs(
    val propertyId: UUID,
    val buyerBankName: String,
    val sellerBankName: String
)

class TransferFullPaymentFlow : ClientStartableFlow {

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
        log.info("TransferFullPaymentFlow.call() invoked")

        try {
            val args = requestBody.getRequestBodyAs(jsonMarshallingService, TransferFullPaymentFlowArgs::class.java)

            val buyerBank = memberLookup.lookup(MemberX500Name.parse(args.buyerBankName))
                ?: throw CordaRuntimeException("Buyer bank not found")
            val sellerBank = memberLookup.lookup(MemberX500Name.parse(args.sellerBankName))
                ?: throw CordaRuntimeException("Seller bank not found")

            val mortgageRef = ledgerService.findUnconsumedStatesByExactType(MortgagePromiseState::class.java, 100, Instant.now())
                .results.singleOrNull { it.state.contractState.id == args.propertyId }
                ?: throw CordaRuntimeException("MortgagePromiseState not found")

            val intentRef = ledgerService.findUnconsumedStatesByExactType(PropertySaleIntentState::class.java, 100, Instant.now())
                .results.singleOrNull { it.state.contractState.id == args.propertyId }
                ?: throw CordaRuntimeException("PropertySaleIntentState not found")

            val totalAmount = mortgageRef.state.contractState.amount + intentRef.state.contractState.buyerOwnCapital

            val state = FullPaymentState(
                id = UUID.randomUUID(),
                propertyId = args.propertyId,
                buyerBank = buyerBank.ledgerKeys.first(),
                sellerBank = sellerBank.ledgerKeys.first(),
                amount = totalAmount,
                participants = listOf(buyerBank.ledgerKeys.first(), sellerBank.ledgerKeys.first())
            )

            val txBuilder = ledgerService.createTransactionBuilder()
                .setNotary(memberLookup.myInfo().name)
                .setTimeWindowBetween(Instant.now(), Instant.now().plus(Duration.ofDays(1)))
                .addOutputState(state)
                .addCommand(FullPaymentCommands.Transfer())
                .addSignatories(state.participants)
                .addReferenceState(mortgageRef.ref)
                .addReferenceState(intentRef.ref)

            val signedTx = txBuilder.toSignedTransaction()
            return flowEngine.subFlow(FinalizeChatSubFlow(signedTx, sellerBank.name))

        } catch (e: Exception) {
            log.warn("Failed to transfer full payment: ${e.message}")
            throw e
        }
    }
}