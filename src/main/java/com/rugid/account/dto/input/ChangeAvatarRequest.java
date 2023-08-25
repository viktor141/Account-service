package com.rugid.account.dto.input;

import org.springframework.web.multipart.MultipartFile;

public record ChangeAvatarRequest(MultipartFile file) {
}
