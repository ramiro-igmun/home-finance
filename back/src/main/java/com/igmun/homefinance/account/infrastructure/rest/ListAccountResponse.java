package com.igmun.homefinance.account.infrastructure.rest;

import java.util.Collection;

public record ListAccountResponse(Collection<AccountDto> accounts) {
}
