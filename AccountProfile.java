package DACS;
import javax.swing.*;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
public class AccountProfile extends JFrame{
	private JTextField txb;
	private JTextField txbDisPlayName;
	private JTextField txbPassWord;
	private JTextField txbNewPass;
	private JTextField txbReEnterPass;
	public AccountProfile() {
        setTitle("Thông tin cá nhân");
        setSize(480, 469);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setLayout(null);
        
        JPanel panel = new JPanel();
        panel.setBounds(29, 25, 400, 64);
        getContentPane().add(panel);
        panel.setLayout(null);
        
        JLabel lblNewLabel = new JLabel("Tên đăng nhập:");
        lblNewLabel.setFont(new Font("Times New Roman", Font.BOLD, 20));
        lblNewLabel.setBounds(10, 10, 143, 42);
        panel.add(lblNewLabel);
        
        txb = new JTextField();
        txb.setEditable(false);
        txb.setBounds(151, 24, 239, 19);
        panel.add(txb);
        txb.setColumns(10);
        
        JPanel panel_1 = new JPanel();
        panel_1.setLayout(null);
        panel_1.setBounds(29, 99, 400, 64);
        getContentPane().add(panel_1);
        
        JLabel lblTnHinTh = new JLabel("Tên hiển thị:");
        lblTnHinTh.setFont(new Font("Times New Roman", Font.BOLD, 20));
        lblTnHinTh.setBounds(10, 10, 143, 42);
        panel_1.add(lblTnHinTh);
        
        txbDisPlayName = new JTextField();
        txbDisPlayName.setColumns(10);
        txbDisPlayName.setBounds(151, 24, 239, 19);
        panel_1.add(txbDisPlayName);
        
        JPanel panel_2 = new JPanel();
        panel_2.setLayout(null);
        panel_2.setBounds(29, 173, 400, 64);
        getContentPane().add(panel_2);
        
        JLabel lblMtKhu = new JLabel("Mật khẩu:");
        lblMtKhu.setFont(new Font("Times New Roman", Font.BOLD, 20));
        lblMtKhu.setBounds(10, 10, 143, 42);
        panel_2.add(lblMtKhu);
        
        txbPassWord = new JTextField();
        txbPassWord.setColumns(10);
        txbPassWord.setBounds(151, 24, 239, 19);
        panel_2.add(txbPassWord);
        
        JPanel panel_3 = new JPanel();
        panel_3.setLayout(null);
        panel_3.setBounds(29, 247, 400, 64);
        getContentPane().add(panel_3);
        
        JLabel lblMtKhuMi = new JLabel("Mật khẩu mới:");
        lblMtKhuMi.setFont(new Font("Times New Roman", Font.BOLD, 20));
        lblMtKhuMi.setBounds(10, 10, 143, 42);
        panel_3.add(lblMtKhuMi);
        
        txbNewPass = new JTextField();
        txbNewPass.setColumns(10);
        txbNewPass.setBounds(151, 24, 239, 19);
        panel_3.add(txbNewPass);
        
        JPanel panel_4 = new JPanel();
        panel_4.setLayout(null);
        panel_4.setBounds(29, 321, 400, 64);
        getContentPane().add(panel_4);
        
        JLabel lblNhpLi = new JLabel("Nhập lại:");
        lblNhpLi.setFont(new Font("Times New Roman", Font.BOLD, 20));
        lblNhpLi.setBounds(10, 10, 143, 42);
        panel_4.add(lblNhpLi);
        
        txbReEnterPass = new JTextField();
        txbReEnterPass.setColumns(10);
        txbReEnterPass.setBounds(151, 24, 239, 19);
        panel_4.add(txbReEnterPass);
        
        JButton btnUpdate = new JButton("Cập nhật");
        btnUpdate.setBounds(249, 395, 85, 21);
        getContentPane().add(btnUpdate);
        
        JButton btnExit = new JButton("Thoát");
        btnExit.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        		dispose();
        	}
        });
        btnExit.setBounds(344, 395, 85, 21);
        getContentPane().add(btnExit);
        setLocationRelativeTo(null);
        setVisible(true);
    }
    public static void main(String[] args) {
        new AccountProfile();
    }
}
