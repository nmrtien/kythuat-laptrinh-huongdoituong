package ptit.service;

import ptit.entity.Email;

import java.util.List;

/** Khai báo nghiệp vụ gửi email. */
public interface IEmail {

    /** Gửi một email. */
    void sendEmail(Email email);

}
