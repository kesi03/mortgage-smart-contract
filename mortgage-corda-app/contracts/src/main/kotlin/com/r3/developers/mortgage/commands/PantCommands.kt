package com.r3.developers.mortgage.commands

import net.corda.v5.ledger.utxo.Command

interface PantCommands : Command {
    class Register : PantCommands
}