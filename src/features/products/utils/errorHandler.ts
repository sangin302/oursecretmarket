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
      title = '이미 판매됨';
      message = '이 상품은 이미 판매되었습니다.';
    } else {
      message = errorData?.message || '현재 요청을 처리할 수 없습니다.';
    }
  } else if (status === 500) {
    title = '서버 오류';
    message = '서버에 문제가 발생했습니다. 잠시 후 다시 시도해주세요.';
  }

  return { title, message };
}
