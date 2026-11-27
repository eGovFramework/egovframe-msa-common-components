package egovframework.com.cop.brd.entity;

import jakarta.persistence.Convert;
import egovframework.com.config.TrimmedCharConverter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity(name = "brdBbsMaster")
@Getter
@Setter
@Table(name = "COMTNBBSMASTER")
public class BbsMaster {

    @Id
    @Column(name = "BBS_ID")
    private String bbsId;

    @Column(name = "BBS_NM")
    private String bbsNm;

    @Column(name = "BBS_INTRCN")
    private String bbsIntrcn;

    @Column(name = "BBS_TY_CODE")
    private String bbsTyCode;

    @Column(name = "REPLY_POSBL_AT")
    private String replyPosblAt;

    @Column(name = "FILE_ATCH_POSBL_AT")
    private String fileAtchPosblAt;

    @Column(name = "ATCH_POSBL_FILE_NUMBER")
    private Integer atchPosblFileNumber;

    @Column(name = "ATCH_POSBL_FILE_SIZE")
    private Long atchPosblFileSize;

    @Column(name = "USE_AT")
    private String useAt;

    @Column(name = "TMPLAT_ID")
    private String tmplatId;

    @Column(name = "CMMNTY_ID")
    private String cmmntyId;

    @Column(name = "FRST_REGISTER_ID")
    private String frstRegisterId;

    @Column(name = "FRST_REGIST_PNTTM")
    private LocalDateTime frstRegistPnttm;

    @Column(name = "LAST_UPDUSR_ID")
    private String lastUpdusrId;

    @Column(name = "LAST_UPDT_PNTTM")
    private LocalDateTime lastUpdtPnttm;

    @Column(name = "BLOG_ID")
    private String blogId;

    @Convert(converter = TrimmedCharConverter.class)
    @Column(name = "BLOG_AT")
    private String blogAt;

}
