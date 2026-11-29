import { Body, Controller, Delete, Get, HttpCode, HttpStatus, Param, Patch, Post, Put, Req, UseGuards } from "@nestjs/common";
import { Throttle } from "@nestjs/throttler";
import type { Request } from "express";
import { JwtAuthGuard } from "../auth/jwt-auth.guard.js";
import {
  AnnouncementDto,
  CampusEmailConfirmDto,
  CampusEmailRequestDto,
  CheckInDto,
  ForumPostDto,
  KtmDto,
  MaterialDto,
  MobileGoogleDto,
  MobileLoginDto,
  MobileRegisterDto,
  MobileReviewDto,
  OrgAdminDto,
  PayDto,
  PayoutDto,
  SessionDoneDto,
  ToggleAttendanceDto,
  UpdateMeDto,
  UpsertClassDto,
} from "./dto/mobile.dto.js";
import { MobileService } from "./mobile.service.js";

type AuthedRequest = Request & { user: { userId: string; email: string } };

/** Token-based auth for the Android app: the access token is returned in the body (no cookie). */
@Controller("mobile/auth")
export class MobileAuthController {
  constructor(private readonly mobile: MobileService) {}

  @Post("register")
  @Throttle({ default: { limit: 5, ttl: 60_000 } })
  register(@Body() body: MobileRegisterDto) { return this.mobile.register(body); }

  @Post("login")
  @HttpCode(HttpStatus.OK)
  @Throttle({ default: { limit: 10, ttl: 60_000 } })
  login(@Body() body: MobileLoginDto) { return this.mobile.login(body.email, body.password); }

  @Post("google")
  @HttpCode(HttpStatus.OK)
  @Throttle({ default: { limit: 10, ttl: 60_000 } })
  google(@Body() body: MobileGoogleDto) { return this.mobile.google(body.idToken); }
}

@Controller("mobile")
@UseGuards(JwtAuthGuard)
export class MobileController {
  constructor(private readonly mobile: MobileService) {}

  @Get("sync")
  sync(@Req() req: AuthedRequest) { return this.mobile.sync(req.user.userId); }

  @Patch("me")
  updateMe(@Req() req: AuthedRequest, @Body() body: UpdateMeDto) { return this.mobile.updateMe(req.user.userId, body); }

  @Post("me/campus-email/request")
  @Throttle({ default: { limit: 5, ttl: 10 * 60_000 } })
  requestOtp(@Req() req: AuthedRequest, @Body() body: CampusEmailRequestDto) { return this.mobile.requestCampusOtp(req.user.userId, body.email); }

  @Post("me/campus-email/confirm")
  @HttpCode(HttpStatus.OK)
  @Throttle({ default: { limit: 10, ttl: 10 * 60_000 } })
  confirmOtp(@Req() req: AuthedRequest, @Body() body: CampusEmailConfirmDto) { return this.mobile.confirmCampusOtp(req.user.userId, body.code); }

  @Post("me/ktm")
  submitKtm(@Req() req: AuthedRequest, @Body() body: KtmDto) { return this.mobile.submitKtm(req.user.userId, body.uri); }

  @Post("classes/:classId/enroll")
  enroll(@Req() req: AuthedRequest, @Param("classId") classId: string) { return this.mobile.enroll(req.user.userId, classId); }

  @Post("enrollments/:id/pay")
  @HttpCode(HttpStatus.OK)
  pay(@Req() req: AuthedRequest, @Param("id") id: string, @Body() body: PayDto) { return this.mobile.pay(req.user.userId, id, body.method); }

  @Post("enrollments/:id/cancel")
  @HttpCode(HttpStatus.OK)
  cancel(@Req() req: AuthedRequest, @Param("id") id: string) { return this.mobile.cancel(req.user.userId, id); }

  @Post("enrollments/:id/certificate")
  @HttpCode(HttpStatus.OK)
  certificate(@Req() req: AuthedRequest, @Param("id") id: string) { return this.mobile.claimCertificate(req.user.userId, id); }

  @Post("classes/:classId/reviews")
  review(@Req() req: AuthedRequest, @Param("classId") classId: string, @Body() body: MobileReviewDto) { return this.mobile.review(req.user.userId, classId, body); }

  @Post("classes/:classId/posts")
  post(@Req() req: AuthedRequest, @Param("classId") classId: string, @Body() body: ForumPostDto) { return this.mobile.post(req.user.userId, classId, body); }

  @Post("notifications/read-all")
  @HttpCode(HttpStatus.OK)
  readAll(@Req() req: AuthedRequest) { return this.mobile.readAll(req.user.userId); }

  // ---------------------------------------------------------------- organizer

  @Put("organizer/classes")
  upsertClass(@Req() req: AuthedRequest, @Body() body: UpsertClassDto) { return this.mobile.upsertClass(req.user.userId, body); }

  @Delete("organizer/classes/:classId")
  deleteClass(@Req() req: AuthedRequest, @Param("classId") classId: string) { return this.mobile.deleteClass(req.user.userId, classId); }

  @Post("organizer/classes/:classId/check-in")
  @HttpCode(HttpStatus.OK)
  checkIn(@Req() req: AuthedRequest, @Param("classId") classId: string, @Body() body: CheckInDto) { return this.mobile.checkIn(req.user.userId, classId, body); }

  @Put("organizer/attendance")
  toggleAttendance(@Req() req: AuthedRequest, @Body() body: ToggleAttendanceDto) { return this.mobile.toggleAttendance(req.user.userId, body); }

  @Patch("organizer/sessions/:sessionId")
  sessionDone(@Req() req: AuthedRequest, @Param("sessionId") sessionId: string, @Body() body: SessionDoneDto) { return this.mobile.setSessionDone(req.user.userId, sessionId, body.done); }

  @Post("organizer/classes/:classId/announcements")
  announce(@Req() req: AuthedRequest, @Param("classId") classId: string, @Body() body: AnnouncementDto) { return this.mobile.announce(req.user.userId, classId, body); }

  @Post("organizer/classes/:classId/materials")
  addMaterial(@Req() req: AuthedRequest, @Param("classId") classId: string, @Body() body: MaterialDto) { return this.mobile.addMaterial(req.user.userId, classId, body); }

  @Delete("organizer/materials/:id")
  deleteMaterial(@Req() req: AuthedRequest, @Param("id") id: string) { return this.mobile.deleteMaterial(req.user.userId, id); }

  @Post("organizer/payouts")
  payout(@Req() req: AuthedRequest, @Body() body: PayoutDto) { return this.mobile.requestPayout(req.user.userId, body); }

  @Post("organizer/admins")
  addAdmin(@Req() req: AuthedRequest, @Body() body: OrgAdminDto) { return this.mobile.addOrgAdmin(req.user.userId, body.email); }

  @Delete("organizer/admins/:id")
  removeAdmin(@Req() req: AuthedRequest, @Param("id") id: string) { return this.mobile.removeOrgAdmin(req.user.userId, id); }
}
