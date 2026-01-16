package com.igmun.homefinance.account.infraestructure.rest;

import com.igmun.homefinance.account.application.CreateAccountService;
import com.igmun.homefinance.account.application.DeleteAccountService;
import com.igmun.homefinance.account.application.GetAllAccountsService;
import com.igmun.homefinance.account.application.UpdateAccountService;
import com.igmun.homefinance.account.domain.Account;
import com.igmun.homefinance.account.domain.AccountType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/v0/accounts")
@RequiredArgsConstructor
public class AccountController {

  private final GetAllAccountsService getAllAccountsService;
  private final CreateAccountService createAccountService;
  private final UpdateAccountService updateAccountService;
  private final DeleteAccountService deleteAccountService;
  private final AccountMapper accountMapper;

  @GetMapping
  public ListAccountResponse getAccounts() {
    List<AccountDto> accounts = accountMapper.fromAccountList(getAllAccountsService.getAllAccounts());
    return new ListAccountResponse(accounts);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public AccountDto createAccount(@RequestBody CreateAccountRequest request) {
    AccountType type = request.type() != null ? AccountType.valueOf(request.type()) : null;
    Account account = createAccountService.createAccount(request.name(), type, request.color());
    return accountMapper.fromAccount(account);
  }

  @PutMapping("/{id}")
  public AccountDto updateAccount(@PathVariable Long id, @RequestBody UpdateAccountRequest request) {
    AccountType type = request.type() != null ? AccountType.valueOf(request.type()) : null;
    Account account = updateAccountService.updateAccount(id, request.name(), type, request.color());
    return accountMapper.fromAccount(account);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteAccount(@PathVariable Long id) {
    deleteAccountService.deleteAccount(id);
  }
}
