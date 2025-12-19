import { menuItemTexts } from '../constants';
import {
  useResendPwdSetupLinkMutation,
  useResendVerificationEmailMutation,
  useResetPwdMutation
} from '@/domains/auth/api';
import { useHandleNoticeStatusMutation } from '@/domains/notice/api';
import { useHandleStaffStatusMutation } from '@/domains/staff/api';
import { useReviewStudentStatusMutation } from '@/domains/student/api';


// not the best place to put that, but with the given time..
const JAVA_REPORT_BASE_URL = import.meta.env.VITE_JAVA_REPORT_BASE_URL || 'http://localhost:8081';

const filenameFromDisposition = (disposition: string | null, fallback: string) => {
  if (!disposition) return fallback;
  const m = disposition.match(/filename="?([^"]+)"?/i);
  return m?.[1] ?? fallback;
};

const downloadBlob = (blob: Blob, filename: string) => {
  const url = window.URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  window.URL.revokeObjectURL(url);
};

const getCookie = (name: string) => {
  const match = document.cookie.match(new RegExp(`(^| )${name}=([^;]+)`));
  return match ? decodeURIComponent(match[2]) : null;
};

export const useHandleMenuAction = () => {
  const [handleStaffStatus] = useHandleStaffStatusMutation();
  const [handleStudentStatus] = useReviewStudentStatusMutation();
  const [resendVerificationEmail] = useResendVerificationEmailMutation();
  const [resendPwdSetupLink] = useResendPwdSetupLinkMutation();
  const [resetPwd] = useResetPwdMutation();
  const [handleNoticeStatus] = useHandleNoticeStatusMutation();


  // i didnt followed the pattern used above because of lack of time
  const downloadReport = async (selectedId: number) => {
    const token = localStorage.getItem('token'); 
    const csrfToken =
      getCookie('XSRF-TOKEN') || getCookie('csrfToken') || ''; 

    const res = await fetch(`${JAVA_REPORT_BASE_URL}/api/v1/students/${selectedId}/report`, {
      method: 'GET',
      credentials: 'include',
      headers: {
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...(csrfToken ? { 'x-csrf-token': csrfToken } : {}),
      },
    });

    if (!res.ok) {
      const text = await res.text().catch(() => '');
      throw new Error(`Failed to download report (${res.status}): ${text}`);
    }

    const blob = await res.blob();
    const disposition = res.headers.get('content-disposition');
    const filename =
      (disposition && disposition.match(/filename="?([^"]+)"?/i)?.[1]) ||
      `student-${selectedId}-report.pdf`;

    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    a.remove();
    window.URL.revokeObjectURL(url);

    return { message: 'Report downloaded.' };
  };



  const handleAction = async (menuItemValue: string, selectedId: number) => {
    const actionHandlers: {
      [key in keyof typeof menuItemTexts]: () => Promise<{ message: string }>;
    } = {
      ENABLE_STAFF_STATUS: () => handleStaffStatus({ id: selectedId, status: true }).unwrap(),
      DISABLE_STAFF_STATUS: () => handleStaffStatus({ id: selectedId, status: false }).unwrap(),
      ENABLE_STUDENT_STATUS: () => handleStudentStatus({ id: selectedId, status: true }).unwrap(),
      DISABLE_STUDENT_STATUS: () => handleStudentStatus({ id: selectedId, status: false }).unwrap(),
      RESEND_VERIFICATION_EMAIL_TO_USER: () =>
        resendVerificationEmail({ userId: selectedId }).unwrap(),
      RESEND_PWD_LINK_EMAIL_TO_USER: () => resendPwdSetupLink({ userId: selectedId }).unwrap(),
      RESET_USER_PWD: () => resetPwd({ userId: selectedId }).unwrap(),
      APPROVE_NOTICE: () => handleNoticeStatus({ id: selectedId, status: 5 }).unwrap(),
      REJECT_NOTICE: () => handleNoticeStatus({ id: selectedId, status: 4 }).unwrap(),
      DELETE_NOTICE: () => handleNoticeStatus({ id: selectedId, status: 6 }).unwrap(),
      DELETE_NOTICE_BY_SELF: () => handleNoticeStatus({ id: selectedId, status: 3 }).unwrap(),
      //you can now download the report
      DOWNLOAD_REPORT: () => downloadReport(selectedId),

    };

    if (actionHandlers[menuItemValue]) {
      return await actionHandlers[menuItemValue]();
    }
    return null;
  };

  return { handleAction };
};
