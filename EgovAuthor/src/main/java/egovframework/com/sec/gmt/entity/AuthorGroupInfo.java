package egovframework.com.sec.gmt.entity;

import javax.persistence.Convert;
import egovframework.com.config.TrimmedCharConverter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity(name="gmtAuthorGroupInfo")
@Getter
@Setter
@Table(name="MSATNAUTHORGROUPINFO")
public class AuthorGroupInfo {

    @Id
    @Column(name="GROUP_ID")
    private String groupId;

    @Column(name="GROUP_NM")
    private String groupNm;

    @Convert(converter = TrimmedCharConverter.class)
    @Column(name="GROUP_CREAT_DE")
    private String groupCreatDe;

    @Column(name="GROUP_DC")
    private String groupDc;

}
