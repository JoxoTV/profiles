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
  equipped_decoration: string;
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

export interface FavoritePayload {
  uuid: string | null;
  username: string;
}

export interface CommentPayload {
  id: string;
  authorUuid: string;
  authorName: string;
  message: string;
  createdAt: number;
  coinCost: number;
  repGranted: number;
}

export interface ViewerPayload {
  uuid: string;
  username: string;
  coins: number;
  ownedFrames: string[];
  equippedFrame: string;
  ownedDecorations: string[];
  equippedDecoration: string;
  rank: string;
}

export interface ProfilePayload {
  uuid: string;
  username: string;
  bio: string;
  favorite: FavoritePayload;
  coinsVisible: boolean;
  coins: number | null;
  rep: number;
  streak: number;
  rank: string;
  equippedFrame: string;
  ownedFrames: string[];
  equippedDecoration: string;
  ownedDecorations: string[];
  badges: string[];
  commentCount: number;
  comments: CommentPayload[];
  playtimeSeconds: number;
  viewer?: ViewerPayload;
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
