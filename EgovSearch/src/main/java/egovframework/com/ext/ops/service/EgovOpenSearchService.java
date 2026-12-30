package egovframework.com.ext.ops.service;

import java.io.IOException;

public interface EgovOpenSearchService {

	void processOpenSearchOperations(Long nttId, BoardVO boardVO) throws IOException;

}
