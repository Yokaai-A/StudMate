import { Type } from "class-transformer";
import {
  ArrayMaxSize,
  IsArray,
  IsBoolean,
  IsEmail,
  IsIn,
  IsInt,
  IsNumber,
  IsOptional,
  IsString,
  Matches,
  Max,
  MaxLength,
  Min,
  MinLength,
  ValidateNested,
} from "class-validator";

const ID_PATTERN = /^[A-Za-z0-9_-]{4,64}$/;

export class MobileRegisterDto {
  @IsString() @MinLength(1) @MaxLength(120) name!: string;
  @IsEmail() @MaxLength(191) email!: string;
  @IsString() @MinLength(6) @MaxLength(72) password!: string;
}

export class MobileLoginDto {
  @IsEmail() @MaxLength(191) email!: string;
  @IsString() @MinLength(1) @MaxLength(72) password!: string;
}

export class MobileGoogleDto {
  @IsString() @MinLength(20) @MaxLength(4096) idToken!: string;
}

export class UpdateMeDto {
  @IsOptional() @IsString() @MinLength(1) @MaxLength(120) name?: string;
  @IsOptional() @IsString() @MaxLength(160) university?: string;
  @IsOptional() @IsString() @MaxLength(160) faculty?: string;
  @IsOptional() @IsString() @MaxLength(160) major?: string;
  @IsOptional() @IsInt() @Min(1) @Max(14) semester?: number;
  @IsOptional() @IsString() @MaxLength(80) academicRole?: string;
  @IsOptional() @IsArray() @ArrayMaxSize(30) @IsString({ each: true }) @MaxLength(80, { each: true }) interests?: string[];
  @IsOptional() @IsString() @MaxLength(2000) bio?: string;
  @IsOptional() @IsString() @MaxLength(500) portfolioUrl?: string;
  @IsOptional() @IsString() @MaxLength(2000) avatarUri?: string;
  @IsOptional() @IsIn(["INDIVIDUAL", "ORGANIZATION"]) organizerType?: string;
  @IsOptional() @IsString() @MaxLength(160) organizationName?: string;
  @IsOptional() @IsBoolean() onboarded?: boolean;
}

export class CampusEmailRequestDto {
  @IsEmail() @MaxLength(191) email!: string;
}

export class CampusEmailConfirmDto {
  @IsString() @Matches(/^\d{6}$/) code!: string;
}

export class KtmDto {
  @IsString() @MinLength(1) @MaxLength(2000) uri!: string;
}

export class PayDto {
  @IsIn(["QRIS", "GOPAY", "DANA", "SHOPEEPAY", "VA_BCA", "VA_BNI", "VA_MANDIRI"]) method!: string;
}

export class MobileReviewDto {
  @IsInt() @Min(1) @Max(5) rating!: number;
  @IsString() @MaxLength(3000) comment!: string;
}

export class ForumPostDto {
  @IsString() @MinLength(1) @MaxLength(4000) content!: string;
  @IsOptional() @IsString() @Matches(ID_PATTERN) parentId?: string;
}

export class SessionInputDto {
  @IsOptional() @IsString() @Matches(ID_PATTERN) id?: string;
  @IsString() @MinLength(1) @MaxLength(191) title!: string;
  @IsOptional() @IsString() @MaxLength(2000) description?: string;
  @IsNumber() startAt!: number;
  @IsInt() @Min(15) @Max(720) durationMinutes!: number;
}

export class UpsertClassDto {
  @IsString() @Matches(ID_PATTERN) id!: string;
  @IsString() @MinLength(1) @MaxLength(191) title!: string;
  @IsString() @MinLength(1) @MaxLength(8000) description!: string;
  @IsOptional() @IsString() @MaxLength(500) topicSummary?: string;
  @IsOptional() @IsIn(["A", "A-", "B+"]) courseGrade?: string;
  @IsIn(["ACADEMIC", "TECH", "BUSINESS", "LANGUAGE", "DESIGN", "CAREER"]) category!: string;
  @IsIn(["TUTORING", "STUDY_GROUP", "WORKSHOP", "BOOTCAMP"]) programType!: string;
  @IsIn(["ONLINE", "OFFLINE", "HYBRID"]) format!: string;
  @IsOptional() @IsArray() @ArrayMaxSize(20) @IsString({ each: true }) @MaxLength(60, { each: true }) tags?: string[];
  @IsOptional() @IsString() @MaxLength(2000) coverUri?: string;
  @IsOptional() @IsInt() @Min(0) @Max(32) coverStyle?: number;
  @IsString() @MaxLength(160) university!: string;
  @IsOptional() @IsString() @MaxLength(500) location?: string;
  @IsOptional() @IsString() @MaxLength(1000) meetingLink?: string;
  @IsInt() @Min(0) @Max(100_000_000) price!: number;
  @IsOptional() @IsInt() @Min(0) @Max(100_000_000) earlyBirdPrice?: number;
  @IsOptional() @IsNumber() earlyBirdUntil?: number;
  @IsInt() @Min(1) @Max(1000) quota!: number;
  @IsBoolean() hasCertificate!: boolean;
  @IsInt() @Min(0) @Max(100) minAttendancePercent!: number;
  @IsOptional() @IsArray() @ArrayMaxSize(20) @IsString({ each: true }) @MaxLength(200, { each: true }) benefits?: string[];
  @IsBoolean() publish!: boolean;
  @IsArray() @ArrayMaxSize(60) @ValidateNested({ each: true }) @Type(() => SessionInputDto) sessions!: SessionInputDto[];
}

export class CheckInDto {
  @IsString() @Matches(ID_PATTERN) sessionId!: string;
  @IsString() @MinLength(1) @MaxLength(256) ticket!: string;
}

export class ToggleAttendanceDto {
  @IsString() @Matches(ID_PATTERN) enrollmentId!: string;
  @IsString() @Matches(ID_PATTERN) sessionId!: string;
  @IsBoolean() attended!: boolean;
}

export class SessionDoneDto {
  @IsBoolean() done!: boolean;
}

export class AnnouncementDto {
  @IsString() @MinLength(1) @MaxLength(191) title!: string;
  @IsString() @MinLength(1) @MaxLength(4000) message!: string;
}

export class MaterialDto {
  @IsString() @MinLength(1) @MaxLength(191) title!: string;
  @IsIn(["SLIDE", "PDF", "RECORDING", "LINK"]) type!: string;
  @IsString() @MinLength(1) @MaxLength(2000) uri!: string;
}

export class PayoutDto {
  @IsInt() @Min(20_000) @Max(100_000_000) amount!: number;
  @IsString() @MinLength(1) @MaxLength(64) destination!: string;
  @IsString() @MinLength(4) @MaxLength(64) accountNumber!: string;
}

export class OrgAdminDto {
  @IsEmail() @MaxLength(191) email!: string;
}
