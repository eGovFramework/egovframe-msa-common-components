// 수정·삭제 전 등록자·수정 가능 상태 확인. 등록자가 아니거나 수정할 수 없는 상태(예: 시작된 설문)면 안내메시지를 보여주고 진행하지 않는다.
// 확인 API 는 현재 화면의 모듈 경로 하위(예: /cop/bls/ownershipCheck)로 호출한다.
function egovOwnershipCheck(resource, keys) {
    const basePath = window.location.pathname.substring(0, window.location.pathname.lastIndexOf('/'));

    return fetch(basePath + '/ownershipCheck', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(Object.assign({resource: resource}, keys))
    })
        .then(function (response) {
            return response.json().then(function (body) {
                if (response.ok && body.owner === true) {
                    return true;
                }
                alert(body.message || '요청처리를 실패하였습니다.');
                return false;
            });
        })
        .catch(function (error) {
            console.error(error);
            alert('요청처리를 실패하였습니다.');
            return false;
        });
}
