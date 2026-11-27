package egovframework.com.uat.uia.entity;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 사용자 정보 (MSATNUSERINFO) 조회 전용
 * 일반회원(GNR)·기업회원(ENT)·업무사용자(USR)를 USER_SE 로 구분하고, 비밀번호는 BCrypt 로 저장한다.
 */
@Entity(name="uiaUserInfo")
@Getter
@Setter
@Table(name="MSATNUSERINFO")
@Immutable
public class UserInfo {

    @Id
    @Column(name="ESNTL_ID")
    private String esntlId;

    @Column(name="USER_ID")
    private String userId;

    @Column(name="PASSWORD")
    private String password;

    @Column(name="USER_SE")
    private String userSe;

    @Column(name="USER_NM")
    private String userNm;

    /** 사용자 상태 (P : 승인). 승인 상태만 로그인할 수 있다. */
    @Column(name="USER_STTUS")
    private String userSttus;

    @Column(name="USER_EMAIL")
    private String userEmail;

    @Column(name="ORGNZT_ID")
    private String orgnztId;

    @Column(name="GROUP_ID")
    private String groupId;

}
