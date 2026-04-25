package com.supermarket.ui;

import com.supermarket.entity.Supplier;
import com.supermarket.service.SupplierService;

import java.util.List;

public class SupplierMenu {
    private SupplierService supplierService = new SupplierService();

    public void show() {
        while (true) {
            showMenu();
            int choice = Main.getIntInput("请选择操作：");
            
            switch (choice) {
                case 1:
                    addSupplier();
                    break;
                case 2:
                    updateSupplier();
                    break;
                case 3:
                    deleteSupplier();
                    break;
                case 4:
                    searchSupplier();
                    break;
                case 5:
                    listAllSuppliers();
                    break;
                case 6:
                    viewCooperationRecord();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("无效的选择，请重新输入！");
            }
        }
    }

    private void showMenu() {
        System.out.println("\n===============================================");
        System.out.println("              供应商管理");
        System.out.println("===============================================");
        System.out.println("1. 添加供应商");
        System.out.println("2. 修改供应商");
        System.out.println("3. 删除供应商");
        System.out.println("4. 搜索供应商");
        System.out.println("5. 查看所有供应商");
        System.out.println("6. 查看合作记录");
        System.out.println("0. 返回主菜单");
        System.out.println("===============================================");
    }

    private void addSupplier() {
        System.out.println("\n--- 添加供应商 ---");
        
        String name = Main.getStringInput("请输入供应商名称：");
        if (name.isEmpty()) {
            System.out.println("供应商名称不能为空！");
            Main.waitForEnter();
            return;
        }
        
        String contactPerson = Main.getStringInput("请输入联系人：");
        String phone = Main.getStringInput("请输入联系电话：");
        String email = Main.getStringInput("请输入邮箱：");
        String address = Main.getStringInput("请输入地址：");
        String supplyCategory = Main.getStringInput("请输入供应品类：");
        
        Supplier supplier = new Supplier(name, contactPerson, phone, email, address, supplyCategory);
        
        try {
            supplierService.addSupplier(supplier);
            System.out.println("供应商添加成功！ID: " + supplier.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("添加失败：" + e.getMessage());
        }
        
        Main.waitForEnter();
    }

    private void updateSupplier() {
        System.out.println("\n--- 修改供应商 ---");
        
        long id = Main.getIntInput("请输入要修改的供应商ID：");
        Supplier supplier = supplierService.getSupplierById(id);
        
        if (supplier == null) {
            System.out.println("未找到该供应商！");
            Main.waitForEnter();
            return;
        }
        
        displaySupplier(supplier);
        
        System.out.println("\n请输入新的信息（直接回车保留原值）：");
        
        String name = Main.getStringInput("供应商名称(" + supplier.getName() + ")：");
        if (!name.isEmpty()) {
            supplier.setName(name);
        }
        
        String contactPerson = Main.getStringInput("联系人(" + supplier.getContactPerson() + ")：");
        if (!contactPerson.isEmpty()) {
            supplier.setContactPerson(contactPerson);
        }
        
        String phone = Main.getStringInput("联系电话(" + supplier.getPhone() + ")：");
        if (!phone.isEmpty()) {
            supplier.setPhone(phone);
        }
        
        String email = Main.getStringInput("邮箱(" + supplier.getEmail() + ")：");
        if (!email.isEmpty()) {
            supplier.setEmail(email);
        }
        
        String address = Main.getStringInput("地址(" + supplier.getAddress() + ")：");
        if (!address.isEmpty()) {
            supplier.setAddress(address);
        }
        
        String supplyCategory = Main.getStringInput("供应品类(" + supplier.getSupplyCategory() + ")：");
        if (!supplyCategory.isEmpty()) {
            supplier.setSupplyCategory(supplyCategory);
        }
        
        try {
            supplierService.updateSupplier(supplier);
            System.out.println("供应商修改成功！");
        } catch (IllegalArgumentException e) {
            System.out.println("修改失败：" + e.getMessage());
        }
        
        Main.waitForEnter();
    }

    private void deleteSupplier() {
        System.out.println("\n--- 删除供应商 ---");
        
        long id = Main.getIntInput("请输入要删除的供应商ID：");
        Supplier supplier = supplierService.getSupplierById(id);
        
        if (supplier == null) {
            System.out.println("未找到该供应商！");
            Main.waitForEnter();
            return;
        }
        
        displaySupplier(supplier);
        
        String confirm = Main.getStringInput("确定要删除该供应商吗？(y/n)：");
        if (confirm.equalsIgnoreCase("y")) {
            supplierService.deleteSupplier(id);
            System.out.println("供应商删除成功！");
        } else {
            System.out.println("取消删除");
        }
        
        Main.waitForEnter();
    }

    private void searchSupplier() {
        System.out.println("\n--- 搜索供应商 ---");
        
        String keyword = Main.getStringInput("请输入供应商名称：");
        List<Supplier> suppliers = supplierService.searchSuppliers(keyword);
        
        if (suppliers.isEmpty()) {
            System.out.println("未找到匹配的供应商！");
        } else {
            displaySupplierList(suppliers);
        }
        
        Main.waitForEnter();
    }

    private void listAllSuppliers() {
        System.out.println("\n--- 所有供应商列表 ---");
        
        List<Supplier> suppliers = supplierService.getAllSuppliers();
        
        if (suppliers.isEmpty()) {
            System.out.println("暂无供应商信息！");
        } else {
            displaySupplierList(suppliers);
        }
        
        Main.waitForEnter();
    }

    private void viewCooperationRecord() {
        System.out.println("\n--- 查看合作记录 ---");
        
        long id = Main.getIntInput("请输入供应商ID：");
        Supplier supplier = supplierService.getSupplierById(id);
        
        if (supplier == null) {
            System.out.println("未找到该供应商！");
            Main.waitForEnter();
            return;
        }
        
        System.out.println("\n供应商：" + supplier.getName());
        System.out.println("---------------------------------------");
        System.out.println("合作记录：");
        
        if (supplier.getCooperationRecord() == null || 
            supplier.getCooperationRecord().isEmpty()) {
            System.out.println("暂无合作记录");
        } else {
            System.out.println(supplier.getCooperationRecord());
        }
        System.out.println("---------------------------------------");
        
        Main.waitForEnter();
    }

    private void displaySupplierList(List<Supplier> suppliers) {
        System.out.println("-----------------------------------------------------------------------------------------------");
        System.out.printf("%-6s %-15s %-10s %-15s %-15s %-15s\n",
            "ID", "名称", "联系人", "电话", "供应品类", "地址");
        System.out.println("-----------------------------------------------------------------------------------------------");
        
        for (Supplier s : suppliers) {
            System.out.printf("%-6d %-15s %-10s %-15s %-15s %-15s\n",
                s.getId(),
                truncate(s.getName(), 15),
                truncate(s.getContactPerson(), 10),
                truncate(s.getPhone(), 15),
                truncate(s.getSupplyCategory(), 15),
                truncate(s.getAddress(), 15)
            );
        }
        System.out.println("-----------------------------------------------------------------------------------------------");
    }

    private void displaySupplier(Supplier supplier) {
        System.out.println("\n供应商信息：");
        System.out.println("---------------------------------------");
        System.out.println("ID: " + supplier.getId());
        System.out.println("名称: " + supplier.getName());
        System.out.println("联系人: " + supplier.getContactPerson());
        System.out.println("电话: " + supplier.getPhone());
        System.out.println("邮箱: " + supplier.getEmail());
        System.out.println("地址: " + supplier.getAddress());
        System.out.println("供应品类: " + supplier.getSupplyCategory());
        System.out.println("---------------------------------------");
    }

    private String truncate(String str, int maxLength) {
        if (str == null) {
            return "";
        }
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength - 3) + "...";
    }
}
