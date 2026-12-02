package egovframework.com.cop.bls.entity;

import javax.persistence.Convert;
import egovframework.com.config.TrimmedCharConverter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity(name="blsBlog")
@Getter
@Setter
@Table(name="COMTNBLOG")
public class Blog {

    @Id
    @Column(name="BLOG_ID")
    private String blogId;

    @Column(name="BLOG_NM")
    private String blogNm;

    @Column(name="BLOG_INTRCN")
    private String blogIntrcn;

    @Column(name="USE_AT")
    private String useAt;

    @Column(name="REGIST_SE_CODE")
    private String registSeCode;

    @Column(name="TMPLAT_ID")
    private String tmplatId;

    @Column(name="FRST_REGIST_PNTTM")
    private LocalDateTime frstRegistPnttm;

    @Column(name="FRST_REGISTER_ID")
    private String frstRegisterId;

    @Column(name="LAST_UPDT_PNTTM")
    private LocalDateTime lastUpdtPnttm;

    @Column(name="LAST_UPDUSR_ID")
    private String lastUpdusrId;

    @Column(name="BBS_ID")
    private String bbsId;

    @Convert(converter = TrimmedCharConverter.class)
    @Column(name="BLOG_AT")
    private String blogAt;

}
