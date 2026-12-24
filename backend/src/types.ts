export interface PlayerRow {
  uuid: string;
  username: string;
  username_lower: string;
  bio: string;
  favorite_uuid: string | null;
  favorite_name: string | null;
  coins: number;
  rep: number;
  streak: number;
  rank: string;
  last_active_date: string | null;
  equipped_frame: string;
  total_playtime_seconds: number;
  uncredited_seconds: number;
  last_heartbeat_at: number | null;
  created_at: number;
  updated_at: number;
}

export interface CommentRow {
  id: string;
  profile_uuid: string;
  author_uuid: string;
  author_name: string;
  message: string;
  created_at: number;
  coin_cost: number;
  rep_granted: number;
}

export interface AuthPlayer {
  uuid: string;
  username: string;
}

export class HttpError extends Error {
  constructor(
    public readonly status: number,
    message: string,
    public readonly code: string,
  ) {
    super(message);
  }
}
