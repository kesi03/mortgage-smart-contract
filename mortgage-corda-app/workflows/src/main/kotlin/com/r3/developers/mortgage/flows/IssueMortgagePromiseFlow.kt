package com.r3.developers.mortgage.flows

import com.r3.developers.cordapptemplate.utxoexample.workflows.FinalizeChatSubFlow
import com.r3.developers.mortgage.commands.MortgagePromiseCommands
import com.r3.developers.mortgage.states.MortgagePromiseState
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

data class IssueMortgagePromiseArgs(
    val buyerName: String,
    val amount: Int,
    val validDays: Long
)

class IssueMortgagePromiseFlow : ClientStartableFlow {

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
        log.info("IssueMortgagePromiseFlow.call() invoked")

        try {
            val args = requestBody.getRequestBodyAs(jsonMarshallingService, IssueMortgagePromiseArgs::class.java)

            val buyer = memberLookup.lookup(MemberX500Name.parse(args.buyerName))
                ?: throw CordaRuntimeException("Buyer not found")

            val now = Instant.now()
            val state = MortgagePromiseState(
                id = UUID.randomUUID(),
                bank = memberLookup.myInfo().ledgerKeys.first(),
                buyer = buyer.ledgerKeys.first(),
                amount = args.amount,
                issuedOn = now,
                validUntil = now.plus(Duration.ofDays(args.validDays)),
                participants = listOf(memberLookup.myInfo().ledgerKeys.first(), buyer.ledgerKeys.first())
            )

            val txBuilder = ledgerService.createTransactionBuilder()
                .setNotary(memberLookup.myInfo().name)
                .setTimeWindowBetween(now, now.plus(Duration.ofDays(1)))
                .addOutputState(state)
                .addCommand(MortgagePromiseCommands.Issue())
                .addSignatories(state.participants)

            val signedTx = txBuilder.toSignedTransaction()
            return flowEngine.subFlow(FinalizeChatSubFlow(signedTx, buyer.name))

        } catch (e: Exception) {
            log.warn("Failed to issue mortgage promise: ${e.message}")
            throw e
        }
    }
}