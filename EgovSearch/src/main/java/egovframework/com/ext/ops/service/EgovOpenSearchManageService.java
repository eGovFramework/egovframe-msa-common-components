package egovframework.com.ext.ops.service;

import java.io.IOException;

public interface EgovOpenSearchManageService {

	void createTextIndex() throws IOException;

	void createVectorIndex() throws IOException;

	void insertTotalData();

	void insertTotalVectorData();

	void deleteIndex(String indexName) throws IOException;

	/** 재처리에 실패한 게시글 수를 반환합니다. */
	int reprocessFailedSync(String syncSttusCode);

}
