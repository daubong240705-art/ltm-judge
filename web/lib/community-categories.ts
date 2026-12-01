export const categories = {
  announcements: 'Thông báo', 'exam-prep': 'Chuẩn bị thi', questions: 'Hỏi đáp', sharing: 'Chia sẻ',
} as const;
export type Category = keyof typeof categories;
export const categoryKeys = ['announcements', 'exam-prep', 'questions', 'sharing'] as const;
