package com.supermarket.ui;

import java.util.InputMismatchException;
import java.util.Scanner;

public abstract class BaseMenu {
    protected static final Scanner scanner = new Scanner(System.in);

    public abstract void show();

    public int getIntInput(String prompt) {
        return getIntInput(prompt, null, null);
    }

    public int getIntInput(String prompt, Integer minValue, Integer maxValue) {
        while (true) {
            try {
                System.out.print(prompt);
                if (!scanner.hasNextLine()) {
                    System.out.println("输入无效，请重新输入！");
                    continue;
                }
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    return -1;
                }
                int value = Integer.parseInt(input);
                
                if (minValue != null && value < minValue) {
                    System.out.println("输入值不能小于 " + minValue + "，请重新输入！");
                    continue;
                }
                
                if (maxValue != null && value > maxValue) {
                    System.out.println("输入值不能大于 " + maxValue + "，请重新输入！");
                    continue;
                }
                
                return value;
            } catch (NumberFormatException e) {
                System.out.println("输入无效，请输入有效的整数！");
            } catch (InputMismatchException e) {
                System.out.println("输入格式错误，请重新输入！");
                scanner.nextLine();
            }
        }
    }

    public double getDoubleInput(String prompt) {
        return getDoubleInput(prompt, null, null);
    }

    public double getDoubleInput(String prompt, Double minValue, Double maxValue) {
        while (true) {
            try {
                System.out.print(prompt);
                if (!scanner.hasNextLine()) {
                    System.out.println("输入无效，请重新输入！");
                    continue;
                }
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    return 0.0;
                }
                double value = Double.parseDouble(input);
                
                if (minValue != null && value < minValue) {
                    System.out.println("输入值不能小于 " + minValue + "，请重新输入！");
                    continue;
                }
                
                if (maxValue != null && value > maxValue) {
                    System.out.println("输入值不能大于 " + maxValue + "，请重新输入！");
                    continue;
                }
                
                return value;
            } catch (NumberFormatException e) {
                System.out.println("输入无效，请输入有效的数字！");
            } catch (InputMismatchException e) {
                System.out.println("输入格式错误，请重新输入！");
                scanner.nextLine();
            }
        }
    }

    public String getStringInput(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "";
        }
        String input = scanner.nextLine().trim();
        return input == null ? "" : input;
    }

    public String getNonEmptyStringInput(String prompt) {
        while (true) {
            String input = getStringInput(prompt);
            if (input.isEmpty()) {
                System.out.println("输入不能为空，请重新输入！");
                continue;
            }
            return input;
        }
    }

    public int getMenuChoice(String prompt, int minChoice, int maxChoice) {
        while (true) {
            int choice = getIntInput(prompt);
            if (choice >= minChoice && choice <= maxChoice) {
                return choice;
            }
            System.out.println("无效的选择，请输入 " + minChoice + " 到 " + maxChoice + " 之间的数字！");
        }
    }

    public boolean confirm(String prompt) {
        while (true) {
            String input = getStringInput(prompt + " (y/n)：");
            if (input.equalsIgnoreCase("y") || input.equalsIgnoreCase("yes")) {
                return true;
            } else if (input.equalsIgnoreCase("n") || input.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("输入无效，请输入 y 或 n！");
        }
    }

    public void waitForEnter() {
        System.out.print("\n按回车键继续...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }

    public void showSeparator() {
        System.out.println("------------------------------------------------");
    }

    public void showTitle(String title) {
        System.out.println("\n================================================");
        System.out.println("              " + title);
        System.out.println("================================================");
    }
}
