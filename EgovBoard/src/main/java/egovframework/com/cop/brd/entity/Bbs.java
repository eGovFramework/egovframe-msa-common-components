package egovframework.com.cop.brd.entity;

import jakarta.persistence.Convert;
import egovframework.com.config.TrimmedCharConverter;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity(name = "brdBbs")
@Getter
@Setter
@Table(name = "COMTNBBS")
public class Bbs {

    @EmbeddedId
    private BbsId bbsId;

    @Column(name = "NTT_NO")
    private Integer nttNo;

    @Column(name = "NTT_SJ")
    private String nttSj;

    @Column(name = "NTT_CN")
    private String nttCn;

    @Column(name = "ANSWER_AT")
    private String answerAt;

    @Column(name = "PARNTSCTT_NO")
    private Integer parntscttNo;

    @Column(name = "ANSWER_LC")
    private Integer answerLc;

    @Column(name = "SORT_ORDR")
    private Integer sortOrdr;

    @Column(name = "RDCNT")
    private Integer rdcnt;

    @Column(name = "USE_AT")
    private String useAt;

    @Convert(converter = TrimmedCharConverter.class)
    @Column(name = "NTCE_BGNDE")
    private String ntceBgnde;

    @Convert(converter = TrimmedCharConverter.class)
    @Column(name = "NTCE_ENDDE")
    private String ntceEndde;

    @Column(name = "NTCR_ID")
    private String ntcrId;

    @Column(name = "NTCR_NM")
    private String ntcrNm;

    @Column(name = "PASSWORD")
    private String password;

    @Column(name = "ATCH_FILE_ID")
    private String atchFileId;

    @Column(name = "NOTICE_AT")
    private String noticeAt;

    @Column(name = "SJ_BOLD_AT")
    private String sjBoldAt;

    @Column(name = "SECRET_AT")
    private String secretAt;

    @Column(name = "FRST_REGIST_PNTTM")
    private LocalDateTime frstRegistPnttm;

    @Column(name = "FRST_REGISTER_ID")
    private String frstRegisterId;

    @Column(name = "LAST_UPDT_PNTTM")
    private LocalDateTime lastUpdtPnttm;

    @Column(name = "LAST_UPDUSR_ID")
    private String lastUpdusrId;

    @Column(name = "BLOG_ID")
    private String blogId;

}
