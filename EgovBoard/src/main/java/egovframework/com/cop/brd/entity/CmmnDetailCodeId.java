package egovframework.com.cop.brd.entity;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import lombok.Data;

import java.io.Serializable;

@Data
@Embeddable
public class CmmnDetailCodeId implements Serializable {

    private static final long serialVersionUID = 8812005503045036495L;

    @Column(name = "CODE_ID")
    private String codeId;

    @Column(name = "CODE")
    private String code;

}
