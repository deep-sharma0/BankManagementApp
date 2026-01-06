package repository;

import domain.Account;
import domain.Customer;

import java.util.*;

public class AccountRepository {
    private final Map<String, Account> accountsByNumbers =new HashMap<>();
    public void save(Account account){
        accountsByNumbers.put(account.getAccountNumber(), account);

    }

    public ArrayList<Account> findAll() {
        return new ArrayList<>(accountsByNumbers.values());
    }

    public Optional<Account> findByNumber(String accountNumber){
        return Optional.ofNullable(accountsByNumbers.get(accountNumber));
    }

    public List<Account> findCustomerId(String id) {
        List<Account> result = new ArrayList<>();
        for(Account a: accountsByNumbers.values()) {
            if(a.getCustomerID().equals(id)){
                result.add(a);
            }
        }
        return result;
    }
}
