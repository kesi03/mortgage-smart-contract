# 🌐 Mortgage Lifecycle Flow API Guide

This guide shows how to invoke each smart contract flow via HTTP POST using Corda REST. Each flow is client-startable and accepts a JSON payload.

---

## 🔧 Base URL

```
POST http://localhost:8888/api/v1/client/flow/{flowClassName}
Content-Type: application/json
```

Replace `{flowClassName}` with the full class name of the flow (e.g. `com.r3.developers.mortgage.flows.PayDepositFlow`).

---

## 🧭 Flow Endpoints and Payloads

### 1. Validate Capital

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.ValidateCapitalFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "buyerName": "O=Buyer,L=Stockholm,C=SE",
  "buyerOwnCapital": 500000
}
```

---

### 2. Issue Mortgage Promise

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.IssueMortgagePromiseFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "bankName": "O=Bank,L=Stockholm,C=SE",
  "buyerName": "O=Buyer,L=Stockholm,C=SE",
  "amount": 1500000
}
```

---

### 3. Sign Intent to Purchase

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.SignIntentFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "buyerName": "O=Buyer,L=Stockholm,C=SE",
  "sellerName": "O=Seller,L=Stockholm,C=SE",
  "buyerOwnCapital": 500000
}
```

---

### 4. Pay Deposit

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.PayDepositFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "buyerName": "O=Buyer,L=Stockholm,C=SE",
  "recipientName": "O=Seller,L=Stockholm,C=SE",
  "amount": 100000
}
```

---

### 5. Pay Agent Fee

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.PayAgentFeeFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "payerName": "O=Buyer,L=Stockholm,C=SE",
  "agentName": "O=Agent,L=Stockholm,C=SE",
  "amount": 30000
}
```

---

### 6. Book Moving Van

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.BookMovingVanFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "customerName": "O=Buyer,L=Stockholm,C=SE",
  "providerName": "O=Mover,L=Stockholm,C=SE",
  "serviceType": "MovingVan"
}
```

---

### 7. Book Cleaning Service

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.BookCleaningServiceFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "customerName": "O=Seller,L=Stockholm,C=SE",
  "providerName": "O=Cleaner,L=Stockholm,C=SE",
  "serviceType": "Cleaning"
}
```

---

### 8. Transfer Full Payment

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.TransferFullPaymentFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "buyerBankName": "O=Bank,L=Stockholm,C=SE",
  "sellerBankName": "O=SellerBank,L=Stockholm,C=SE"
}
```

---

### 9. Settle Seller’s Mortgage

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.SettleMortgageFlow`

**JSON:**
```json
{
  "sellerBankName": "O=SellerBank,L=Stockholm,C=SE",
  "lenderName": "O=Lender,L=Stockholm,C=SE",
  "amount": 1200000
}
```

---

### 10. Record Tax Obligation

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.RecordTaxObligationFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "sellerName": "O=Seller,L=Stockholm,C=SE",
  "taxAuthorityName": "O=TaxAuthority,L=Stockholm,C=SE",
  "salePrice": 2000000,
  "deductibleCosts": 300000,
  "taxRate": 0.22
}
```

---

### 11. Transfer Ownership

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.TransferOwnershipFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "newOwnerName": "O=Buyer,L=Stockholm,C=SE"
}
```

---

### 12. Register Pant

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.RegisterPantFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "lenderName": "O=Bank,L=Stockholm,C=SE",
  "landRegistryName": "O=LandRegistry,L=Stockholm,C=SE",
  "amount": 1500000
}
```

---

### 13. Activate Insurance

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.ActivateInsuranceFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "buyerName": "O=Buyer,L=Stockholm,C=SE",
  "insurerName": "O=Insurer,L=Stockholm,C=SE",
  "policyId": "POLICY-12345",
  "coverageStart": "2025-11-10T00:00:00Z"
}
```

---

### 14. Submit Address Change

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.SubmitAddressChangeFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "buyerName": "O=Buyer,L=Stockholm,C=SE",
  "sellerName": "O=Seller,L=Stockholm,C=SE",
  "taxAuthorityName": "O=TaxAuthority,L=Stockholm,C=SE",
  "newAddress": "Birger Jarlsgatan 12, 114 34 Stockholm"
}
```

---

### 15. Transfer Electricity Contract

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.TransferElectricityContractFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "sellerName": "O=Seller,L=Stockholm,C=SE",
  "buyerName": "O=Buyer,L=Stockholm,C=SE",
  "providerName": "O=ElectricityProvider,L=Stockholm,C=SE"
}
```

---

### 16. Transfer Internet Contract

**URL:**  
`POST /api/v1/client/flow/com.r3.developers.mortgage.flows.TransferInternetContractFlow`

**JSON:**
```json
{
  "propertyId": "uuid-here",
  "sellerName": "O=Seller,L=Stockholm,C=SE",
  "buyerName": "O=Buyer,L=Stockholm,C=SE",
  "providerName": "O=InternetProvider,L=Stockholm,C=SE"
}
```

---

## 🧪 Testing Tips

- Replace `"uuid-here"` with a valid UUID from your ledger.
- Use Postman or `curl` to send requests.
- Ensure your Corda node is running and REST server is listening on port `8888`.

---
