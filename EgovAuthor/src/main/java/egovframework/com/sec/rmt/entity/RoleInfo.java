package egovframework.com.sec.rmt.entity;

import javax.persistence.Convert;
import egovframework.com.config.TrimmedCharConverter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity(name="rmtRoleInfo")
@Getter
@Setter
@Table(name="MSATNROLEINFO")
public class RoleInfo {

    @Id
    @Column(name="ROLE_CODE")
    private String roleCode;

    @Column(name="ROLE_NM")
    private String roleNm;

    @Column(name="ROLE_PTTRN")
    private String rolePttrn;

    @Column(name="ROLE_DC")
    private String roleDc;

    @Column(name="ROLE_TY")
    private String roleTy;

    @Column(name="ROLE_SORT")
    private String roleSort;

    @Convert(converter = TrimmedCharConverter.class)
    @Column(name="ROLE_CREAT_DE")
    private String roleCreatDe;

}
