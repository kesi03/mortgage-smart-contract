package com.r3.developers.mortgage.commands

import net.corda.v5.ledger.utxo.Command

interface MortgageSettlementCommands : Command {
    class Settle : MortgageSettlementCommands
}