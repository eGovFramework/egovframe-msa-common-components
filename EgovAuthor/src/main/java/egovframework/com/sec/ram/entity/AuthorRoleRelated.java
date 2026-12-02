package egovframework.com.sec.ram.entity;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity(name="ramAuthorRoleRelated")
@Getter
@Setter
@Table(name="MSATNAUTHORROLERELATE")
public class AuthorRoleRelated {

    @EmbeddedId
    private AuthorRoleRelatedId authorRoleRelatedId;

    @Column(name="CREAT_DT")
    private LocalDateTime creatDt;

}
