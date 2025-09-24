export interface ErrorHandlerResult {
  title: string;
  message: string;
}

export function handleApiError(
  err: any,
  defaultTitle: string,
  defaultMessage: string,
): ErrorHandlerResult {
  const status = err?.response?.status;
  const errorData = err?.response?.data;

  let title = defaultTitle;
  let message = defaultMessage;

  if (status === 400) {
    title = '입력 오류';
    if (errorData?.errors?.length > 0) {
      const errorMessages = errorData.errors.map((error: any) => error.reason).join(', ');
      message = errorMessages;
    } else {
      message = errorData?.message || '입력값이 올바르지 않습니다.';
    }
  } else if (status === 401) {
    title = '인증 필요';
    message = '로그인이 필요합니다. 로그인 후 다시 시도해주세요.';
  } else if (status === 422) {
    title = '처리 불가';
    if (errorData?.errors?.length > 0) {
      // 잔액 부족 등 특별한 422 에러 처리
      const balanceError = errorData.errors.find((error: any) => error.field === 'price');
      if (balanceError && errorData.code === 'INSUFFICIENT_FUNDS') {
        title = '잔액 부족';
        message = balanceError.reason;
      } else {
        const errorMessages = errorData.errors.map((error: any) => error.reason).join(', ');
        message = errorMessages;
      }
    } else if (errorData?.code === 'PRODUCT_ALREADY_SOLD') {
      title = '판매 완료';
      message = '이 상품은 판매가 완료되었습니다.';
    } else if (errorData?.code === 'COMMENT_TOO_LONG') {
      title = '댓글 길이 초과';
      message = '댓글은 500자 이하로 입력해주세요.';
    } else if (errorData?.code === 'INVALID_PARENT_COMMENT') {
      title = '잘못된 댓글 참조';
      message = '존재하지 않는 댓글에 답글을 달 수 없습니다.';
    } else if (errorData?.code === 'COMMENT_DEPTH_EXCEEDED') {
      title = '답글 깊이 초과';
      message = '답글은 최대 3단계까지만 가능합니다.';
    } else {
      message = errorData?.message || '현재 요청을 처리할 수 없습니다.';
    }
  } else if (status === 500) {
    title = '서버 오류';
    message = '서버에 문제가 발생했습니다. 잠시 후 다시 시도해주세요.';
  }

  return { title, message };
}
