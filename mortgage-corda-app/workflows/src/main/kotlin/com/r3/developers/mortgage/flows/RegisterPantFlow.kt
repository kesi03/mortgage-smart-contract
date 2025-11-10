package com.r3.developers.mortgage.flows

import com.r3.developers.cordapptemplate.utxoexample.workflows.FinalizeChatSubFlow
import com.r3.developers.mortgage.commands.PantCommands
import com.r3.developers.mortgage.states.PantState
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

data class RegisterPantFlowArgs(
    val propertyId: UUID,
    val lenderName: String,
    val landRegistryName: String,
    val amount: Int
)

class RegisterPantFlow : ClientStartableFlow {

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
        log.info("RegisterPantFlow.call() invoked")

        try {
            val args = requestBody.getRequestBodyAs(jsonMarshallingService, RegisterPantFlowArgs::class.java)

            val lender = memberLookup.lookup(MemberX500Name.parse(args.lenderName))
                ?: throw CordaRuntimeException("Lender not found")
            val registry = memberLookup.lookup(MemberX500Name.parse(args.landRegistryName))
                ?: throw CordaRuntimeException("Land Registry not found")

            val state = PantState(
                id = UUID.randomUUID(),
                propertyId = args.propertyId,
                lender = lender.ledgerKeys.first(),
                landRegistry = registry.ledgerKeys.first(),
                amount = args.amount,
                registered = true,
                participants = listOf(lender.ledgerKeys.first(), registry.ledgerKeys.first())
            )

            val txBuilder = ledgerService.createTransactionBuilder()
                .setNotary(memberLookup.myInfo().name)
                .setTimeWindowBetween(Instant.now(), Instant.now().plus(Duration.ofDays(1)))
                .addOutputState(state)
                .addCommand(PantCommands.Register())
                .addSignatories(state.participants)

            val signedTx = txBuilder.toSignedTransaction()
            return flowEngine.subFlow(FinalizeChatSubFlow(signedTx, registry.name))

        } catch (e: Exception) {
            log.warn("Failed to register pant: ${e.message}")
            throw e
        }
    }
}