package com.r3.developers.mortgage.flows

import com.r3.developers.cordapptemplate.utxoexample.workflows.FinalizeChatSubFlow
import com.r3.developers.mortgage.commands.UtilityTransferCommands
import com.r3.developers.mortgage.states.UtilityTransferState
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

data class TransferElectricityContractFlowArgs(
    val propertyId: UUID,
    val sellerName: String,
    val buyerName: String,
    val providerName: String
)

class TransferElectricityContractFlow : ClientStartableFlow {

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
        log.info("TransferElectricityContractFlow.call() invoked")

        try {
            val args = requestBody.getRequestBodyAs(jsonMarshallingService, TransferElectricityContractFlowArgs::class.java)

            val seller = memberLookup.lookup(MemberX500Name.parse(args.sellerName))
                ?: throw CordaRuntimeException("Seller not found")
            val buyer = memberLookup.lookup(MemberX500Name.parse(args.buyerName))
                ?: throw CordaRuntimeException("Buyer not found")
            val provider = memberLookup.lookup(MemberX500Name.parse(args.providerName))
                ?: throw CordaRuntimeException("Provider not found")

            val state = UtilityTransferState(
                id = UUID.randomUUID(),
                propertyId = args.propertyId,
                utilityType = "Electricity",
                seller = seller.ledgerKeys.first(),
                buyer = buyer.ledgerKeys.first(),
                provider = provider.ledgerKeys.first(),
                transferred = true,
                participants = listOf(seller.ledgerKeys.first(), buyer.ledgerKeys.first(), provider.ledgerKeys.first())
            )

            val txBuilder = ledgerService.createTransactionBuilder()
                .setNotary(memberLookup.myInfo().name)
                .setTimeWindowBetween(Instant.now(), Instant.now().plus(Duration.ofDays(1)))
                .addOutputState(state)
                .addCommand(UtilityTransferCommands.Transfer())
                .addSignatories(state.participants)

            val signedTx = txBuilder.toSignedTransaction()
            return flowEngine.subFlow(FinalizeChatSubFlow(signedTx, provider.name))

        } catch (e: Exception) {
            log.warn("Failed to transfer electricity contract: ${e.message}")
            throw e
        }
    }
}