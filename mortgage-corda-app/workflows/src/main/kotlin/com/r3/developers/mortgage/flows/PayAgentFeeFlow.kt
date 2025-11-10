package com.r3.developers.mortgage.flows

import com.r3.developers.cordapptemplate.utxoexample.workflows.FinalizeChatSubFlow
import com.r3.developers.mortgage.commands.AgentFeeCommands
import com.r3.developers.mortgage.states.AgentFeeState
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

data class PayAgentFeeFlowArgs(
    val propertyId: UUID,
    val propertyPrice: Int,
    val sellerName: String,
    val agentName: String,
    val amount: Int
)

class PayAgentFeeFlow : ClientStartableFlow {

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
        log.info("PayAgentFeeFlow.call() invoked")

        try {
            val args = requestBody.getRequestBodyAs(jsonMarshallingService, PayAgentFeeFlowArgs::class.java)

            val seller = memberLookup.lookup(MemberX500Name.parse(args.sellerName))
                ?: throw CordaRuntimeException("Seller not found")
            val agent = memberLookup.lookup(MemberX500Name.parse(args.agentName))
                ?: throw CordaRuntimeException("Agent not found")

            val state = AgentFeeState(
                id = UUID.randomUUID(),
                propertyId = args.propertyId,
                propertyPrice = args.propertyPrice,
                seller = seller.ledgerKeys.first(),
                agent = agent.ledgerKeys.first(),
                amount = args.amount,
                participants = listOf(seller.ledgerKeys.first(), agent.ledgerKeys.first()),
            )

            val txBuilder = ledgerService.createTransactionBuilder()
                .setNotary(memberLookup.myInfo().name)
                .setTimeWindowBetween(Instant.now(), Instant.now().plus(Duration.ofDays(1)))
                .addOutputState(state)
                .addCommand(AgentFeeCommands.Record())
                .addSignatories(state.participants)

            val signedTx = txBuilder.toSignedTransaction()
            return flowEngine.subFlow(FinalizeChatSubFlow(signedTx, agent.name))

        } catch (e: Exception) {
            log.warn("Failed to record agent fee: ${e.message}")
            throw e
        }
    }
}