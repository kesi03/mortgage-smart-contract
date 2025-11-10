package com.r3.developers.mortgage.commands

import net.corda.v5.ledger.utxo.Command

interface TaxObligationCommands : Command {
    class Record : TaxObligationCommands
    class Finalize : TaxObligationCommands
}