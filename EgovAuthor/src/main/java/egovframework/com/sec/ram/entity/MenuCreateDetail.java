package egovframework.com.sec.ram.entity;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity(name="ramMenuCreateDetail")
@Getter
@Setter
@Table(name="MSATNMENUCREATDTLS")
public class MenuCreateDetail {

    @EmbeddedId
    private MenuCreateDetailId menuCreateDetailId;

    @Column(name="MAPNG_CREAT_ID")
    private String mapngCreatId;

}
