package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.util.faker.BannerFinancialTransactionFaker;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;
import ec.edu.ucuenca.mspasarelapagos.repository.BannerFinancialTransactionRepository;
import ec.edu.ucuenca.mspasarelapagos.service.DataFakerService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentTransactionDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DataFakerServiceImpl implements DataFakerService {

    private final BannerFinancialTransactionRepository transactionRepository;
    private final PaymentTransactionDetailsService detailsService;

    @Transactional
    public void generateAndSaveFakeTransactions(int count) {
        BannerFinancialTransactionFaker faker = new BannerFinancialTransactionFaker(detailsService);
        List<BannerFinancialTransaction> transactions = faker.generateTransactionsWithBalances();
        transactionRepository.saveAll(transactions);
    }
}
