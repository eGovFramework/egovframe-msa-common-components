package egovframework.com.uat.uia.service;

public interface EgovLoginManageService {

    LoginDTO actionLogin(LoginVO loginVO);

    LoginPolicyVO loginPolicy(LoginPolicyVO loginPolicyVO);

    boolean isLocked(LoginVO loginVO, int lockCount);

    boolean recordLoginFailure(LoginVO loginVO, int lockCount);

    void clearLoginFailure(LoginVO loginVO);

}
