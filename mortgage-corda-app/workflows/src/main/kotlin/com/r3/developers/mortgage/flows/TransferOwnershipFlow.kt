package com.r3.developers.mortgage.flows

import com.r3.developers.cordapptemplate.utxoexample.workflows.FinalizeChatSubFlow
import com.r3.developers.mortgage.commands.OwnershipCommands
import com.r3.developers.mortgage.states.OwnershipState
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

data class TransferOwnershipFlowArgs(
    val propertyId: UUID,
    val newOwnerName: String
)

class TransferOwnershipFlow : ClientStartableFlow {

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
        log.info("TransferOwnershipFlow.call() invoked")

        try {
            val args = requestBody.getRequestBodyAs(jsonMarshallingService, TransferOwnershipFlowArgs::class.java)

            val newOwner = memberLookup.lookup(MemberX500Name.parse(args.newOwnerName))
                ?: throw CordaRuntimeException("New owner not found")

            val inputStateAndRef = ledgerService.findUnconsumedStatesByExactType(OwnershipState::class.java, 100, Instant.now())
                .results.singleOrNull { it.state.contractState.propertyId == args.propertyId }
                ?: throw CordaRuntimeException("OwnershipState not found for property ${args.propertyId}")

            val inputState = inputStateAndRef.state.contractState

            val outputState = inputState.copy(
                owner = newOwner.ledgerKeys.first(),
                participants = listOf(newOwner.ledgerKeys.first())
            )

            val txBuilder = ledgerService.createTransactionBuilder()
                .setNotary(inputStateAndRef.state.notaryName)
                .setTimeWindowBetween(Instant.now(), Instant.now().plus(Duration.ofDays(1)))
                .addInputState(inputStateAndRef.ref)
                .addOutputState(outputState)
                .addCommand(OwnershipCommands.Transfer())
                .addSignatories(inputState.owner, outputState.owner)

            val signedTx = txBuilder.toSignedTransaction()
            return flowEngine.subFlow(FinalizeChatSubFlow(signedTx, newOwner.name))

        } catch (e: Exception) {
            log.warn("Failed to transfer ownership: ${e.message}")
            throw e
        }
    }
}