export function examDuration(milliseconds: number, round = Math.floor) {
  const seconds = Math.max(0, round(milliseconds / 1000));
  return `${String(Math.floor(seconds / 60)).padStart(2, '0')}:${String(seconds % 60).padStart(2, '0')}`;
}
