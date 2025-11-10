package com.r3.developers.mortgage.flows

import java.util.UUID

// Flow arguments passed via REST
data class TransferMortgageFlowArgs(val id: UUID, val newBorrowerName: String)

