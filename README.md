# Mortgage Smart Contract

# Set up
## Client
```bash
cd corda-client
./install.sh
source ~/.bashrc
corda-cli --version
```

## Install K8s nodes
```bash
cd infrastructure
./install.bash
```

# Corda Nodes
To run your Swedish house-buying CorDapp on Kubernetes, you’ll need to define **virtual nodes** for each party involved in the transaction. These nodes represent legal identities and hold their own ledger states, flows, and CorDapp logic.
---

## 🧱 Virtual Nodes for Swedish House Buying

Here’s a complete list of virtual nodes:

| **Node Name**       | **X.500 Identity**                                                                 | **Role**                      |
|---------------------|-------------------------------------------------------------------------------------|-------------------------------|
| `buyer-node`        | `CN=Buyer, OU=Mortgage, O=PrivateParty, L=Stockholm, C=SE`                          | Initiates purchase, receives ownership |
| `seller-node`       | `CN=Seller, OU=Mortgage, O=PrivateParty, L=Stockholm, C=SE`                         | Transfers ownership, pays tax |
| `estate-agent-node` | `CN=EstateAgent, OU=RealEstate, O=Fastighetsbyrån, L=Stockholm, C=SE`              | Facilitates signing, receives fee |
| `buyers-bank-node`  | `CN=BuyersBank, OU=Finance, O=Nordea, L=Stockholm, C=SE`                            | Issues mortgage, registers pant |
| `sellers-bank-node` | `CN=SellersBank, OU=Finance, O=Swedbank, L=Stockholm, C=SE`                         | Clears seller’s mortgage |
| `land-registry-node`| `CN=LandRegistry, OU=Government, O=Lantmäteriet, L=Gävle, C=SE`                     | Registers ownership and pant |
| `tax-authority-node`| `CN=TaxAuthority, OU=Government, O=Skatteverket, L=Stockholm, C=SE`                | Receives tax and address updates |
| `insurer-node`       | `CN=Insurer, OU=Insurance, O=Folksam, L=Stockholm, C=SE`                           | Activates buyer’s home insurance |
| `electricity-node`   | `CN=ElectricityProvider, OU=Utilities, O=Vattenfall, L=Stockholm, C=SE`           | Transfers electricity contract |
| `internet-node`      | `CN=InternetProvider, OU=Utilities, O=ComHem, L=Stockholm, C=SE`                  | Transfers internet contract |
| `moving-node`        | `CN=MovingCompany, OU=Logistics, O=Flyttbolaget, L=Stockholm, C=SE`               | Handles van booking and return |
| `cleaning-node`      | `CN=CleaningService, OU=Logistics, O=RentHemma, L=Stockholm, C=SE`                | Handles cleaning before exchange |

---

