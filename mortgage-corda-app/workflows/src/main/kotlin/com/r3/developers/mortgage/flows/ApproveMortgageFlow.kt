package com.r3.developers.mortgage.flows

import com.r3.developers.cordapptemplate.utxoexample.workflows.FinalizeChatSubFlow
import com.r3.developers.mortgage.commands.MortgageCommands
import com.r3.developers.mortgage.states.MortgageState
import net.corda.v5.application.flows.*
import net.corda.v5.application.marshalling.JsonMarshallingService
import net.corda.v5.application.membership.MemberLookup
import net.corda.v5.base.annotations.Suspendable
import net.corda.v5.base.exceptions.CordaRuntimeException
import net.corda.v5.ledger.utxo.UtxoLedgerService
import org.slf4j.LoggerFactory
import java.time.Duration
import java.time.Instant
import java.util.*


class ApproveMortgageFlow : ClientStartableFlow {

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
        log.info("ApproveMortgageFlow.call() invoked")

        try {
            val flowArgs = requestBody.getRequestBodyAs(jsonMarshallingService, ApproveMortgageFlowArgs::class.java)

            val stateAndRef = ledgerService.findUnconsumedStatesByExactType(MortgageState::class.java, 100, Instant.now())
                .results.singleOrNull { it.state.contractState.id == flowArgs.id }
                ?: throw CordaRuntimeException("No unique MortgageState with id ${flowArgs.id} found.")

            val inputState = stateAndRef.state.contractState
            val myInfo = memberLookup.myInfo()

            val members = inputState.participants.map {
                memberLookup.lookup(it) ?: throw CordaRuntimeException("Member not found for public key $it.")
            }
            val counterparty = (members - myInfo).singleOrNull()
                ?: throw CordaRuntimeException("Expected one counterparty other than initiator.")

            val outputState = inputState.approve()

            val txBuilder = ledgerService.createTransactionBuilder()
                .setNotary(stateAndRef.state.notaryName)
                .setTimeWindowBetween(Instant.now(), Instant.now().plusMillis(Duration.ofDays(1).toMillis()))
                .addInputState(stateAndRef.ref)
                .addOutputState(outputState)
                .addCommand(MortgageCommands.Approve())
                .addSignatories(outputState.participants)

            val signedTx = txBuilder.toSignedTransaction()

            return flowEngine.subFlow(FinalizeChatSubFlow(signedTx, counterparty.name))

        } catch (e: Exception) {
            log.warn("Failed to approve mortgage: ${e.message}")
            throw e
        }
    }
}