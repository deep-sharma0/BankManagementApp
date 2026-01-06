package service.impl;

import domain.Account;
import domain.Customer;
import domain.Transaction;
import domain.Type;
import repository.AccountRepository;
import repository.CustomerRepository;
import repository.TransactionRepository;
import service.BankService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class BankServiceImpl implements BankService {

    private final AccountRepository accountRepository = new AccountRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();

    @Override
    public String openAccount(String name, String email, String accountType) {

        String customerId= UUID.randomUUID().toString();
        Customer c = new Customer(customerId,name,email);
        customerRepository.save(c);
//        String accountNumber=UUID.randomUUID().toString();
        String accountNumber = getAccountNumber();
        Account a = new Account(accountNumber,customerId,accountType, (double) 0);
        accountRepository.save(a);
        return accountNumber;
    }

    @Override
    public List<Account> listAccounts() {
        return accountRepository.findAll().stream().sorted(Comparator.comparing(Account::getAccountNumber))
                .collect(Collectors.toList());
    }

    @Override
    public void deposit(String accountNumber, Double amount, String note) {
      Account account = accountRepository.findByNumber(accountNumber)
              .orElseThrow(()-> new RuntimeException("Account not Found: "+accountNumber));
          account.setBalance(account.getBalance()+amount);
          Transaction transaction=new Transaction(UUID.randomUUID().toString(),Type.DEPOSIT,account.getAccountNumber(),amount, LocalDateTime.now(),note);
          transactionRepository.add(transaction);


    }

    @Override
    public void withdraw(String accountNumber, Double amount,String note) {
        Account account = accountRepository.findByNumber(accountNumber)
                .orElseThrow(()-> new RuntimeException("Account not Found: "+accountNumber));
        if(account.getBalance() < amount) throw new RuntimeException("Insufficiant Balance!!");
            account.setBalance(account.getBalance()-amount);
        Transaction transaction=new Transaction(UUID.randomUUID().toString(),Type.WITHDRAW,account.getAccountNumber(),amount, LocalDateTime.now(),note);
        transactionRepository.add(transaction);
    }

    @Override
    public void Transfer(String fromAcc, String toAcc, Double amount, String note) {
        if(fromAcc.equals(toAcc)) throw new RuntimeException("can't transfer to your own account");
        Account from= accountRepository.findByNumber(fromAcc)
                .orElseThrow(()-> new RuntimeException("Account not Found: "+fromAcc));
        Account to= accountRepository.findByNumber(toAcc)
                .orElseThrow(()-> new RuntimeException("Account not Found: "+toAcc));
        if(from.getBalance() < amount) throw new RuntimeException("Insufficiant Balance!!");
        to.setBalance(to.getBalance()+amount);
        from.setBalance(from.getBalance()-amount);
        Transaction transaction1=new Transaction(UUID.randomUUID().toString(),Type.TRANSFER_OUT, from.getAccountNumber(),amount, LocalDateTime.now(),note);
        transactionRepository.add(transaction1);
        Transaction transaction2=new Transaction(UUID.randomUUID().toString(),Type.TRANSFER_IN,to.getAccountNumber(),amount, LocalDateTime.now(),note);
        transactionRepository.add(transaction2);
        

    }

    @Override
    public List<Transaction> getStatement(String accountNumber) {
        return transactionRepository.findByAccount(accountNumber).stream()
                .sorted(Comparator.comparing(Transaction::getTimeStamp))
                .collect(Collectors.toList());
    }

    @Override
    public List<Account> searchAccountByCustomerName(String q) {
        String query=(q==null)? "" : q.toLowerCase();
        List<Account> result = new ArrayList<>();
        for(Customer c: customerRepository.findAll()) {
            if(c.getName().toLowerCase().contains(query)){
                result.addAll(accountRepository.findCustomerId(c.getId()));

            }
        }
        result.sort(Comparator.comparing(Account::getAccountNumber));
        return result;
    }

    private String getAccountNumber() {
        int size = accountRepository.findAll().size()+1;
        return String.format("AC%06d",size);
    }
}
