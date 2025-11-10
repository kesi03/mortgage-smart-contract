package com.r3.developers.mortgage.flows

import com.r3.developers.cordapptemplate.utxoexample.workflows.FinalizeChatSubFlow
import com.r3.developers.mortgage.commands.MortgageSettlementCommands
import com.r3.developers.mortgage.states.MortgageSettlementState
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

data class SettleMortgageFlowArgs(
    val sellerBankName: String,
    val lenderName: String,
    val amount: Int
)

class SettleMortgageFlow : ClientStartableFlow {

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
        log.info("SettleMortgageFlow.call() invoked")

        try {
            val args = requestBody.getRequestBodyAs(jsonMarshallingService, SettleMortgageFlowArgs::class.java)

            val sellerBank = memberLookup.lookup(MemberX500Name.parse(args.sellerBankName))
                ?: throw CordaRuntimeException("Seller bank not found")
            val lender = memberLookup.lookup(MemberX500Name.parse(args.lenderName))
                ?: throw CordaRuntimeException("Lender not found")

            val state = MortgageSettlementState(
                id = UUID.randomUUID(),
                sellerBank = sellerBank.ledgerKeys.first(),
                lender = lender.ledgerKeys.first(),
                amount = args.amount,
                settled = true,
                participants = listOf(sellerBank.ledgerKeys.first(), lender.ledgerKeys.first())
            )

            val txBuilder = ledgerService.createTransactionBuilder()
                .setNotary(memberLookup.myInfo().name)
                .setTimeWindowBetween(Instant.now(), Instant.now().plus(Duration.ofDays(1)))
                .addOutputState(state)
                .addCommand(MortgageSettlementCommands.Settle())
                .addSignatories(state.participants)

            val signedTx = txBuilder.toSignedTransaction()
            return flowEngine.subFlow(FinalizeChatSubFlow(signedTx, lender.name))

        } catch (e: Exception) {
            log.warn("Failed to settle mortgage: ${e.message}")
            throw e
        }
    }
}