const poses = { idle: '00_Idle', thinking: '01_Thinking', working: '02_Working', attention: '03_Attention',
  success: '04_Success', error: '05_Error', resting: '06_Resting' } as const;
export type Pose = keyof typeof poses;

export function Mascot({ code, state = 'idle' }: { code: 'PM' | 'BA' | 'BE' | 'TEST'; state?: Pose } | { code: 'LEAD'; state?: 'idle' }) {
  return <img className={`mascot mascot-${state}`} src={`/mascot/${code}/${code}_${poses[state]}.svg`} width={48} height={48}
    alt="" aria-hidden="true" draggable={false} decoding="async" />;
}
