package practice;

import java.util.Optional;

import org.springframework.stereotype.Repository;

/** A small store: it asks a repository for the entity, and gives back a record. */
@Repository
public class TaxpayerStore {

    private final TaxpayerRepository taxpayers;

    public TaxpayerStore(TaxpayerRepository taxpayers) {
        this.taxpayers = taxpayers;
    }

    public Optional<TaxpayerView> find(String taxpayerRef) {
        return taxpayers.findByTaxpayerRef(taxpayerRef)
                .map(found -> new TaxpayerView(found.getFullName(), found.getCity()));
    }
}
