import { Module } from "@nestjs/common";
import { AuthModule } from "../auth/auth.module.js";
import { MailModule } from "../mail/mail.module.js";
import { MobileAuthController, MobileController } from "./mobile.controller.js";
import { MobileService } from "./mobile.service.js";

@Module({
  imports: [AuthModule, MailModule],
  controllers: [MobileAuthController, MobileController],
  providers: [MobileService],
})
export class MobileModule {}
