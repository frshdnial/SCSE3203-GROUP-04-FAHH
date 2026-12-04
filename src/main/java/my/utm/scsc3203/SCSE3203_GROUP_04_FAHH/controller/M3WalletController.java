package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.WalletService;

/** M3 customer pages: withdrawal, reinvestment and donation demo screens. */
@Controller
public class M3WalletController {

    private final WalletService wallets;

    public M3WalletController(WalletService wallets) {
        this.wallets = wallets;
    }

    @GetMapping("/customer/wallet/withdraw")
    public String withdraw(@SessionAttribute("user") User user, Model model) {
        addWallet(model, user, "withdraw", "Withdraw", "Transfer your eWallet funds to your bank account.");
        return "m3-wallet/withdraw";
    }

    @GetMapping("/customer/wallet/reinvest")
    public String reinvest(@SessionAttribute("user") User user, Model model) {
        addWallet(model, user, "reinvest", "Reinvest", "Put your available funds into an Etiqa plan.");
        return "m3-wallet/reinvest";
    }

    @GetMapping("/customer/wallet/donate")
    public String donate(@SessionAttribute("user") User user, Model model) {
        addWallet(model, user, "donate", "Donate", "Support a charity or community fund.");
        return "m3-wallet/donate";
    }

    private void addWallet(Model model, User user, String section, String title, String subtitle) {
        model.addAttribute("wallet", wallets.walletOf(user));
        model.addAttribute("section", section);
        model.addAttribute("pageTitle", title);
        model.addAttribute("pageSubtitle", subtitle);
    }
}
