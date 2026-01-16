package com.igmun.homefinance.account.infraestructure.rest;

import java.util.Collection;

public record ListAccountResponse(Collection<AccountDto> accounts) {
}
