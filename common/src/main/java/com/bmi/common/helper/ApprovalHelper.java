package com.bmi.common.helper;

import com.bmi.common.enums.ApprovalStatus;
import com.bmi.common.error.CommonErrorCode;
import com.bmi.common.util.PreconditionUtil;

public final class ApprovalHelper {

    private ApprovalHelper() {
        // can't instantiate
    }

    public static void assertApprovalStatusIsWaitingForApproval(ApprovalStatus approvalStatus,
                                                                CommonErrorCode commonErrorCode) {
        PreconditionUtil.assertTrue(approvalStatus.equals(ApprovalStatus.WAITING_FOR_APPROVAL), commonErrorCode,
                "can't approve or reject because approval status is " + approvalStatus);
    }

    public static void assertApprovalStatusIsCancel(ApprovalStatus approvalStatus,
        CommonErrorCode commonErrorCode) {
        PreconditionUtil.assertTrue(approvalStatus.equals(ApprovalStatus.CANCELLED), commonErrorCode,
            "can't cancel because approval status is " + approvalStatus);
    }

    public static void assertApprovalStatusIsRejected(ApprovalStatus approvalStatus,
        CommonErrorCode commonErrorCode) {
        PreconditionUtil.assertTrue(approvalStatus.equals(ApprovalStatus.REJECTED), commonErrorCode,
            "can't create because approval status is " + approvalStatus);
    }

    public static void assertApprovalIsNotExists(ApprovalStatus approvalStatus) {
        PreconditionUtil.assertTrue(!approvalStatus.equals(ApprovalStatus.WAITING_FOR_APPROVAL),
            CommonErrorCode.APPROVAL_ALREADY_EXISTS, "data already in revision");
    }
}
