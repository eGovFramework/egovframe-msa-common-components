package egovframework.com.uat.uia.repository;

import egovframework.com.uat.uia.entity.UserInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository("uiaEgovUserInfoRepository")
public interface EgovUserInfoRepository extends JpaRepository<UserInfo, String> {

    Optional<UserInfo> findByUserIdAndUserSe(String userId, String userSe);

}
