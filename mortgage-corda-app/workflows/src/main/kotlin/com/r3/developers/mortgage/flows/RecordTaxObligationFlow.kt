package com.r3.developers.mortgage.flows

import com.r3.developers.cordapptemplate.utxoexample.workflows.FinalizeChatSubFlow
import com.r3.developers.mortgage.commands.TaxObligationCommands
import com.r3.developers.mortgage.states.TaxObligationState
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

data class RecordTaxObligationFlowArgs(
    val propertyId: UUID,
    val sellerName: String,
    val taxAuthorityName: String,
    val salePrice: Int,
    val deductibleCosts: Int,
    val taxRate: Double
)

class RecordTaxObligationFlow : ClientStartableFlow {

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
        log.info("RecordTaxObligationFlow.call() invoked")

        try {
            val args = requestBody.getRequestBodyAs(jsonMarshallingService, RecordTaxObligationFlowArgs::class.java)

            val seller = memberLookup.lookup(MemberX500Name.parse(args.sellerName))
                ?: throw CordaRuntimeException("Seller not found")
            val taxAuthority = memberLookup.lookup(MemberX500Name.parse(args.taxAuthorityName))
                ?: throw CordaRuntimeException("Tax authority not found")

            val profit = args.salePrice - args.deductibleCosts
            val taxAmount = (profit * args.taxRate).toInt()

            val state = TaxObligationState(
                id = UUID.randomUUID(),
                propertyId = args.propertyId,
                seller = seller.ledgerKeys.first(),
                taxAuthority = taxAuthority.ledgerKeys.first(),
                salePrice = args.salePrice,
                deductibleCosts = args.deductibleCosts,
                taxableProfit = profit,
                taxRate = args.taxRate,
                taxAmount = taxAmount,
                finalized = false,
                participants = listOf(seller.ledgerKeys.first(), taxAuthority.ledgerKeys.first())
            )

            val txBuilder = ledgerService.createTransactionBuilder()
                .setNotary(memberLookup.myInfo().name)
                .setTimeWindowBetween(Instant.now(), Instant.now().plus(Duration.ofDays(1)))
                .addOutputState(state)
                .addCommand(TaxObligationCommands.Record())
                .addSignatories(state.participants)

            val signedTx = txBuilder.toSignedTransaction()
            return flowEngine.subFlow(FinalizeChatSubFlow(signedTx, taxAuthority.name))

        } catch (e: Exception) {
            log.warn("Failed to record tax obligation: ${e.message}")
            throw e
        }
    }
}