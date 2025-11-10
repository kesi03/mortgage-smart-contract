package com.r3.developers.mortgage.flows

import com.r3.developers.cordapptemplate.utxoexample.workflows.FinalizeChatSubFlow
import com.r3.developers.mortgage.commands.InsuranceActivationCommands
import com.r3.developers.mortgage.states.InsuranceActivationState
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

data class ActivateInsuranceFlowArgs(
    val propertyId: UUID,
    val buyerName: String,
    val insurerName: String,
    val policyId: String,
    val coverageStart: Instant
)

class ActivateInsuranceFlow : ClientStartableFlow {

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
        log.info("ActivateInsuranceFlow.call() invoked")

        try {
            val args = requestBody.getRequestBodyAs(jsonMarshallingService, ActivateInsuranceFlowArgs::class.java)

            val buyer = memberLookup.lookup(MemberX500Name.parse(args.buyerName))
                ?: throw CordaRuntimeException("Buyer not found")
            val insurer = memberLookup.lookup(MemberX500Name.parse(args.insurerName))
                ?: throw CordaRuntimeException("Insurer not found")

            val state = InsuranceActivationState(
                id = UUID.randomUUID(),
                propertyId = args.propertyId,
                buyer = buyer.ledgerKeys.first(),
                insurer = insurer.ledgerKeys.first(),
                policyId = args.policyId,
                coverageStart = args.coverageStart,
                activated = true,
                participants = listOf(buyer.ledgerKeys.first(), insurer.ledgerKeys.first())
            )

            val txBuilder = ledgerService.createTransactionBuilder()
                .setNotary(memberLookup.myInfo().name)
                .setTimeWindowBetween(Instant.now(), Instant.now().plus(Duration.ofDays(1)))
                .addOutputState(state)
                .addCommand(InsuranceActivationCommands.Activate())
                .addSignatories(state.participants)

            val signedTx = txBuilder.toSignedTransaction()
            return flowEngine.subFlow(FinalizeChatSubFlow(signedTx, insurer.name))

        } catch (e: Exception) {
            log.warn("Failed to activate insurance: ${e.message}")
            throw e
        }
    }
}