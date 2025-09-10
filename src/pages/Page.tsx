import React, { useState } from 'react';
import InputText from '../components/atoms/InputText';

const SamplePage = () => {
  const [productName, setProductName] = useState('');
  const [subjectiveAnswer, setSubjectiveAnswer] = useState('');
  const [productDetail, setProductDetail] = useState('');

  return (
    <div className="mx-auto max-w-md space-y-6 p-6">
      <div>
        <InputText
          label="상품명"
          showLabel={true}
          size="sm"
          value={productName}
          onChange={(e) => setProductName(e.target.value)}
          placeholder="상품명을 입력하세요"
        />
      </div>

      <div>
        <InputText
          label="주관식 답변"
          showLabel={true} // 라벨 숨김
          size="md"
          value={subjectiveAnswer}
          onChange={(e) => setSubjectiveAnswer(e.target.value)}
          placeholder="주관식 답변을 입력하세요"
        />
      </div>

      <div>
        <InputText
          label="이메일"
          showLabel={true} // 라벨 숨김
          size="lg"
          value={subjectiveAnswer}
          onChange={(e) => setSubjectiveAnswer(e.target.value)}
          placeholder="여기에 답변을 입력하세요."
        />
      </div>

      <div>
        <label className="mb-1 block font-semibold">상품 상세 설명</label>
        <InputText
          size="xlg"
          value={productDetail}
          onChange={(e) => setProductDetail(e.target.value)}
          placeholder="상품 상세 설명을 입력하세요"
        />
      </div>
    </div>
  );
};

export default SamplePage;
