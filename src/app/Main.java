package app;

import service.BankService;
import service.impl.BankServiceImpl;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc=new Scanner(System.in);
        BankService bankService = new BankServiceImpl();
        System.out.println("Welcome to Console Bank");
        boolean running = true;
        while(running){
        System.out.println("""
                1) Open Account
                2) Deposit
                3) Withdraw
                4) Transfer
                5) Account Statement
                6) List Accounts
                7) Get Account by Customer Name
                0) Exit
                """);
        System.out.println("CHOOSE: ");
        String choice=sc.nextLine().trim();
        System.out.println("Choice: "+choice);
        switch (choice){
            case "1" -> openAccount(sc, bankService);
            case "2" -> deposit(sc, bankService);
            case "3" -> withdraw(sc, bankService);
            case "4" -> transfer(sc, bankService);
            case "5" -> statement(sc,bankService);
            case "6" -> listAccount(sc, bankService);
            case "7" -> searchAccount(sc, bankService);

            case "0" -> running=false;

        }
        }
    }

    private static void openAccount(Scanner sc, BankService bankService) {
        System.out.println("Customer Name: ");
        String name=sc.nextLine().trim();
        System.out.println("Customer email: ");
        String email=sc.nextLine().trim();
        System.out.println("Account Type(SAVINGS/CURRENT): ");
        String accountType=sc.nextLine().trim();
        System.out.println("Initial Deposite(Optional, blank for 0): ");
        String amountStr=sc.nextLine().trim();
        Double initial = Double.valueOf(amountStr);
       String accountNumber= bankService.openAccount(name,email,accountType);
       if(initial>0){
           bankService.deposit(accountNumber,initial,"Initial Deposit");

       }
       System.out.println(STR."Account opened Successfully: \{accountNumber}");
    }

    private static void deposit(Scanner sc,BankService bankService) {
        System.out.println("Account Number: ");
        String accountNumber= sc.nextLine().trim();
        System.out.println("Amount: ");
        Double amount = Double.valueOf(sc.nextLine().trim());
        bankService.deposit(accountNumber,amount,"Deposit");
        System.out.println("Successfully deposited");


    }

    private static void withdraw(Scanner sc, BankService bankService) {
        System.out.println("Account Number: ");
        String accountNumber= sc.nextLine().trim();
        System.out.println("Amount: ");
        Double amount = Double.valueOf(sc.nextLine().trim());
        bankService.withdraw(accountNumber,amount,"Withdraw");
        System.out.println("Successfully Withdrawn");
    }

    private static void transfer(Scanner sc, BankService bankService) {
        System.out.println("From Account: ");
        String from= sc.nextLine().trim();
        System.out.println("To Account: ");
        String to= sc.nextLine().trim();
        System.out.println("Amount: ");
        Double amount = Double.valueOf(sc.nextLine().trim());
        bankService.Transfer(from,to,amount,"Transfer");
        System.out.println("Successfully Transfered");
    }

    private static void statement(Scanner sc, BankService bankService) {
        System.out.println("Account Number: ");
        String accountNumber= sc.nextLine().trim();
        bankService.getStatement(accountNumber).forEach(t->{
            System.out.println(t.getTimeStamp() + " | " + t.getType() + " | " + t.getAmount() + " | " + t.getNote() + " | " );
        });
    }

    private static void listAccount(Scanner sc, BankService bankService) {
        bankService.listAccounts().forEach(a -> {
            System.out.println(a.getAccountNumber() + " | " + a.getAccountType() + " | " + a.getBalance());
        });
    }

    private static void searchAccount(Scanner sc, BankService bankService) {
     System.out.println("Customer Name Contains: ");
     String q= sc.nextLine().trim();
     bankService.searchAccountByCustomerName(q).forEach(a-> System.out.println(a.getAccountNumber() + " | " + a.getAccountType()  + " | " + a.getBalance()));
    }


}
